package com.itsaky.androidide.actions.text

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.InputType
import android.util.Xml
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.*
import androidx.core.widget.doAfterTextChanged
import com.itsaky.androidide.actions.ActionData
import com.itsaky.androidide.actions.EditorRelatedAction
import com.itsaky.androidide.idetooltips.TooltipTag
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader

/** In-memory draft for simple framework layouts. Project-aware Design stays in Layout Editor. */
class XmlSplitAction(override val order: Int) : EditorRelatedAction() {
    override val id = "ucas.xml.split"
    override fun retrieveTooltipTag(isReadOnlyContext: Boolean) = TooltipTag.EDITOR_TOOLBAR_PREVIEW_LAYOUT

    init { label = "XML Split Preview" }

    override fun prepare(data: ActionData) {
        super.prepare(data)
        val file = data.getEditor()?.file
        visible = visible && file?.extension == "xml" && file?.parentFile?.name?.startsWith("layout") == true
        enabled = visible && data.getEditor()?.isEditable == true
    }

    override suspend fun execAction(data: ActionData): Boolean {
        val editor = data.getEditor() ?: return false
        val original = editor.text.toString()
        if (original.length > 100000) {
            Toast.makeText(editor.context, "Use Layout Editor for large files", Toast.LENGTH_LONG).show()
            return false
        }
        val ctx = data.getActivity() ?: return false
        val dialog = Dialog(ctx, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar)
        val body = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        val actions = LinearLayout(ctx)
        body.addView(HorizontalScrollView(ctx).apply { addView(actions) })
        val status = TextView(ctx).apply { setPadding(16,8,16,8) }
        body.addView(status)
        val panes = LinearLayout(ctx)
        body.addView(panes, LinearLayout.LayoutParams(-1,0,1f))
        val source = EditText(ctx).apply {
            gravity = Gravity.TOP or Gravity.START
            typeface = Typeface.MONOSPACE
            textSize = 13f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            setText(original)
        }
        val preview = FrameLayout(ctx)
        val viewport = ScrollView(ctx).apply {
            isFillViewport = true
            addView(preview, ViewGroup.LayoutParams(-1,-2))
        }
        panes.addView(source)
        panes.addView(viewport)
        fun arrange(horizontal: Boolean) {
            panes.orientation = if (horizontal) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            for (v in listOf(source,viewport)) {
                v.layoutParams = if (horizontal) LinearLayout.LayoutParams(0,-1,1f) else LinearLayout.LayoutParams(-1,0,1f)
            }
        }
        arrange(ctx.resources.configuration.screenWidthDp >= 600)
        val render = Runnable {
            preview.removeAllViews()
            try {
                val renderer = FrameworkXml(ctx)
                preview.addView(renderer.inflate(source.text.toString()))
                status.text = "Framework preview • literal values only • ${renderer.count} views"
            } catch (e: Exception) {
                status.text = e.message ?: "Check the XML syntax"
            }
        }
        source.doAfterTextChanged {
            source.removeCallbacks(render)
            source.postDelayed(render,350)
        }
        fun command(title: String, action: () -> Unit) {
            actions.addView(Button(ctx).apply {
                text = title
                isAllCaps = false
                setOnClickListener { action() }
            })
        }
        command("Code") { source.visibility = View.VISIBLE; viewport.visibility = View.GONE }
        command("Split") { source.visibility = View.VISIBLE; viewport.visibility = View.VISIBLE }
        command("Design") { source.visibility = View.GONE; viewport.visibility = View.VISIBLE }
        command("Rotate split") { arrange(panes.orientation == LinearLayout.VERTICAL) }
        command("Refresh") { render.run() }
        command("Palette") {
            val names = FrameworkXml.tags.toTypedArray()
            android.app.AlertDialog.Builder(ctx).setTitle("Insert at cursor").setItems(names) { _, i ->
                val tag = names[i]
                val end = if (tag in FrameworkXml.groups) ">\n\n</$tag>" else " />"
                source.visibility = View.VISIBLE
                source.text.insert(source.selectionStart.coerceAtLeast(0),
                    "<$tag android:layout_width=\"wrap_content\" android:layout_height=\"wrap_content\"$end")
            }.show()
        }
        command("Apply to editor") {
            if (editor.text.toString() != original || !editor.isEditable) {
                status.text = "Editor changed. Close and reopen to avoid overwriting it."
            } else {
                val draft = source.text.toString()
                if (original != draft) {
                    val text = editor.text
                    val last = text.lineCount - 1
                    text.replace(0, 0, last, text.getColumnCount(last), draft)
                }
                dialog.dismiss()
            }
        }
        command("Cancel") { dialog.cancel() }
        dialog.setOnCancelListener {
            if (source.text.toString() != original) {
                android.app.AlertDialog.Builder(ctx).setTitle("Discard XML changes?")
                    .setNegativeButton("Keep editing") { _, _ -> dialog.show() }
                    .setPositiveButton("Discard",null).setCancelable(false).show()
            }
        }
        dialog.setOnDismissListener { source.removeCallbacks(render) }
        dialog.setContentView(body)
        dialog.show()
        dialog.window?.setLayout(-1,-1)
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        render.run()
        return true
    }
}

private class FrameworkXml(private val context: Context) {
    companion object {
        val groups = listOf("LinearLayout","FrameLayout","ScrollView")
        val tags = groups + listOf("TextView","Button","EditText","CheckBox","RadioButton","Switch","ImageView","ImageButton","Spinner","ProgressBar")
        const val ANDROID = "http://schemas.android.com/apk/res/android"
    }

    var count = 0
    private val parser = Xml.newPullParser()
    private fun attr(name: String) = parser.getAttributeValue(ANDROID,name)
    private fun size(value: String?, fallback: Int = -2): Int = when (value) {
        null -> fallback
        "match_parent", "fill_parent" -> -1
        "wrap_content" -> -2
        else -> {
            val dp = value.removeSuffix("dp").removeSuffix("dip").toFloatOrNull()
            require(dp != null && dp in 0f..4096f) { "Use Layout Editor for dimension $value" }
            (dp * context.resources.displayMetrics.density).toInt()
        }
    }

    fun inflate(xml: String): View {
        require(xml.length <= 100000 && !xml.contains("<!DOCTYPE",true)) { "Unsupported document size or declaration" }
        parser.setInput(StringReader(xml))
        val stack = ArrayList<View>()
        var root: View? = null
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                XmlPullParser.START_TAG -> {
                    require(++count <= 150 && stack.size < 24) { "Use Layout Editor for complex layouts" }
                    val name = parser.name.removePrefix("android.widget.")
                    require(name in tags) { "Open Layout Editor for $name" }
                    val view = Class.forName("android.widget.$name").asSubclass(View::class.java)
                        .getConstructor(Context::class.java).newInstance(context)
                    val width = size(attr("layout_width"))
                    val height = size(attr("layout_height"))
                    if (view is LinearLayout) view.orientation = if (attr("orientation") == "vertical") 1 else 0
                    if (view is TextView) {
                        view.text = attr("text") ?: ""
                        view.hint = attr("hint")
                        attr("textSize")?.removeSuffix("sp")?.toFloatOrNull()?.let { view.textSize = it.coerceIn(1f,150f) }
                        attr("textColor")?.takeIf { it.startsWith("#") }?.let { view.setTextColor(Color.parseColor(it)) }
                        if (attr("gravity") == "center") view.gravity = Gravity.CENTER
                        if (attr("textStyle") == "bold") view.setTypeface(view.typeface, Typeface.BOLD)
                    }
                    attr("background")?.takeIf { it.startsWith("#") }?.let { view.setBackgroundColor(Color.parseColor(it)) }
                    attr("padding")?.let { val p = size(it); view.setPadding(p,p,p,p) }
                    view.visibility = when (attr("visibility")) {
                        "gone" -> View.GONE
                        "invisible" -> View.INVISIBLE
                        else -> View.VISIBLE
                    }
                    val parent = stack.lastOrNull()
                    val params: ViewGroup.MarginLayoutParams = if (parent is LinearLayout) {
                        LinearLayout.LayoutParams(width,height,attr("layout_weight")?.toFloatOrNull()?.coerceIn(0f,100f) ?: 0f)
                    } else FrameLayout.LayoutParams(width,height)
                    val margin = size(attr("layout_margin"),0)
                    params.setMargins(margin,margin,margin,margin)
                    view.layoutParams = params
                    if (parent == null) {
                        require(root == null) { "Expected one root" }
                        root = view
                    } else {
                        require(parent is ViewGroup && parent.javaClass.simpleName in groups) { "Invalid parent at line ${parser.lineNumber}" }
                        parent.addView(view)
                    }
                    stack.add(view)
                }
                XmlPullParser.END_TAG -> stack.removeAt(stack.lastIndex)
            }
        }
        return requireNotNull(root) { "Enter a layout" }
    }
}

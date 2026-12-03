// Adapted from https://github.com/Erfan-TAV/car-maintenance-tracker
package eu.kanade.tachiyomi.util.system

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import logcat.LogPriority
import tachiyomi.core.common.util.system.logcat

private const val MY_FILES = "com.sec.android.app.myfiles"

// Samsung's own save action, undocumented. Takes ACTION_CREATE_DOCUMENT's type and title and returns the file the same way.
private const val MY_FILES_CREATE_DOCUMENT = "$MY_FILES.CREATE_DOCUMENT"

/** [intent] sent to Samsung's My Files as [myFilesAction] where My Files can answer it, else unchanged. */
private fun Context.inMyFiles(intent: Intent, myFilesAction: String): Intent {
    val myFilesIntent = Intent(intent).setAction(myFilesAction).setPackage(MY_FILES)
    // A My Files update could close the activity to other apps.
    val isOpen = packageManager.resolveActivity(myFilesIntent, 0)?.activityInfo?.exported == true
    return if (isOpen) myFilesIntent else intent
}

/**
 * [ActivityResultContracts.CreateDocument] that saves in Samsung's My Files where it exists. Keep one instance across
 * recompositions: it holds the file name until the result comes back.
 */
class CreateDocumentInMyFiles(mimeType: String) : ActivityResultContract<String, Uri?>() {

    private val createDocument = ActivityResultContracts.CreateDocument(mimeType)
    private var context: Context? = null
    private var fileName: String? = null

    override fun createIntent(context: Context, input: String): Intent {
        this.context = context.applicationContext
        fileName = input
        return context.inMyFiles(createDocument.createIntent(context, input), MY_FILES_CREATE_DOCUMENT)
    }

    override fun parseResult(resultCode: Int, intent: Intent?): Uri? {
        val uri = createDocument.parseResult(resultCode, intent) ?: return null
        // My Files swaps the name's extension for its MIME type's, which drops ones Android doesn't know (.tachibk).
        if (uri.authority == MediaStore.AUTHORITY) {
            try {
                val name = ContentValues().apply { put(MediaStore.MediaColumns.DISPLAY_NAME, fileName) }
                context?.contentResolver?.update(uri, name, null, null)
            } catch (e: Exception) {
                logcat(LogPriority.WARN, e) { "Couldn't name the file $fileName" }
            }
        }
        return uri
    }
}

/**
 * [ActivityResultContracts.GetContent] that picks in Samsung's My Files where it exists. GET_CONTENT, not
 * OPEN_DOCUMENT: My Files answers it, and elsewhere the system picker offers other file apps for it.
 */
class GetContentInMyFiles : ActivityResultContracts.GetContent() {
    override fun createIntent(context: Context, input: String): Intent {
        return context.inMyFiles(super.createIntent(context, input), Intent.ACTION_GET_CONTENT)
    }
}

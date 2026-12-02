package com.cocido.oficios

import android.content.Context
import android.content.res.XmlResourceParser
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser

/**
 * La sesión cifrada (EncryptedSharedPreferences) y los borradores sensibles no pueden viajar en
 * backups: la MasterKey vive en el Keystore del equipo y no se respalda, así que un restore deja
 * un keyset que no se descifra o filtra datos privados.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BackupRulesTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun legacyFullBackupExcludesSensitiveStorage() {
        val excludes = allExcludes(R.xml.backup_rules)
        assertTrue("excludes=$excludes", EXPECTED_EXCLUDES.all { it in excludes })
    }

    @Test
    fun dataExtractionRulesExcludeSensitiveStorageForCloudAndDeviceTransfer() {
        val bySection = mutableMapOf<String, MutableSet<Pair<String, String>>>()
        var section = ""
        context.resources.getXml(R.xml.data_extraction_rules).use { parser ->
            while (parser.next() != XmlPullParser.END_DOCUMENT) {
                if (parser.eventType != XmlPullParser.START_TAG) continue
                when (parser.name) {
                    "cloud-backup", "device-transfer" -> section = parser.name
                    "exclude" -> {
                        val domain = parser.domain().orEmpty()
                        if (domain.isNotEmpty()) {
                            bySection.getOrPut(section) { mutableSetOf() } += domain to parser.path()
                        }
                    }
                }
            }
        }
        val cloud = bySection["cloud-backup"].orEmpty()
        val transfer = bySection["device-transfer"].orEmpty()
        assertTrue("cloud=$bySection", EXPECTED_EXCLUDES.all { it in cloud })
        assertTrue("transfer=$bySection", EXPECTED_EXCLUDES.all { it in transfer })
    }

    private fun allExcludes(resId: Int): Set<Pair<String, String>> {
        val result = mutableSetOf<Pair<String, String>>()
        context.resources.getXml(resId).use { parser ->
            while (parser.next() != XmlPullParser.END_DOCUMENT) {
                if (parser.eventType == XmlPullParser.START_TAG && parser.name == "exclude") {
                    val domain = parser.domain().orEmpty()
                    if (domain.isNotEmpty()) {
                        result += domain to parser.path()
                    }
                }
            }
        }
        return result
    }

    private fun XmlResourceParser.domain(): String? = getAttributeValue(null, "domain")

    private fun XmlResourceParser.path(): String = getAttributeValue(null, "path").orEmpty()

    private inline fun <T> XmlResourceParser.use(block: (XmlResourceParser) -> T): T =
        try { block(this) } finally { close() }

    private companion object {
        val EXPECTED_EXCLUDES = setOf(
            "sharedpref" to "oficios_session_encrypted.xml",
            "sharedpref" to "oficios_registration_draft_encrypted.xml",
            "file" to "datastore/register_trade_draft.preferences_pb",
            "database" to "template_jetcom.db",
        )
    }
}

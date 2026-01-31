package fr.app.providers

import android.content.ContentUris
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import fr.app.providers.ui.theme.ProvidersTheme

data class Contact(
    val id: Long,
    val name: String,
    val uri: Uri,
    val number: String
)


class MainActivity : ComponentActivity() {

    private val viewModel by viewModels<ContactViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestPermissions(
           arrayOf(android.Manifest.permission.READ_CONTACTS),
            0,
        )
        val contacts = mutableListOf<Contact>()

        contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
            ),
            "",
            arrayOf(),
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val contactIdColumn = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val numberColumn = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val nameColumn = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)

                val contactId = cursor.getLong(contactIdColumn)
                val number = cursor.getString(numberColumn)
                val name = cursor.getString(nameColumn)
                val uri = ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, contactId)


                contacts.add(Contact(id = contactId, name = name, uri = uri, number = number))
            }
            println("Contacts: $contacts")
            viewModel.updateContacts(contacts)
        }


        enableEdgeToEdge()
        setContent {
            ProvidersTheme {
                Scaffold() { innerPadding ->
                    LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        items(viewModel.contacts) { contact ->
                            Text("${contact.name} - ${contact.number}")
                        }
                    }
                }

            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ProvidersTheme {
        Greeting("Android")
    }
}
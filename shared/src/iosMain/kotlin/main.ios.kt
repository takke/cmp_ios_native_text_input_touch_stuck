import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PlatformImeOptions
import androidx.compose.ui.text.input.usingNativeTextInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController() = ComposeUIViewController {
  ReproApp()
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ReproApp() {
  var useNativeTextInput by remember { mutableStateOf(true) }
  // Diagnostic only: what Compose currently believes about the fingers on the screen.
  var pointers by remember { mutableStateOf("-") }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.White)
      .pointerInput(Unit) {
        awaitPointerEventScope {
          while (true) {
            // Observe in the Initial pass and never consume.
            val event = awaitPointerEvent(PointerEventPass.Initial)
            pointers = "${event.type}, down=${event.changes.count { it.pressed }}"
            println("REPRO pointer $pointers ${event.changes.map { "${it.id.value}:${it.pressed}@${it.position}" }}")
          }
        }
      }
      .safeDrawingPadding()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      CounterButton("A")
      TextButton("Native input: ${if (useNativeTextInput) "ON" else "OFF"}") {
        useNativeTextInput = !useNativeTextInput
      }
    }

    // Recreate the field when the option is switched.
    key(useNativeTextInput) {
      BasicTextField(
        state = rememberTextFieldState("hello world"),
        modifier = Modifier
          .fillMaxWidth()
          .height(100.dp)
          .border(1.dp, Color.Gray)
          .padding(12.dp),
        textStyle = TextStyle(fontSize = 20.sp),
        keyboardOptions = KeyboardOptions(
          platformImeOptions = PlatformImeOptions { usingNativeTextInput(useNativeTextInput) }
        ),
      )
    }

    Spacer(Modifier.height(140.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      CounterButton("B")
      CounterButton("C")
    }
    BasicText("Last pointer event: $pointers")
  }
}

/** Shows how many clicks and long clicks Compose has delivered to it. */
@Composable
private fun CounterButton(name: String) {
  var clicks by remember { mutableIntStateOf(0) }
  var longClicks by remember { mutableIntStateOf(0) }
  TextButton(
    text = "$name  click=$clicks long=$longClicks",
    onLongClick = {
      longClicks++
      println("REPRO $name LONG CLICK $longClicks")
    },
    onClick = {
      clicks++
      println("REPRO $name CLICK $clicks")
    },
  )
}

@Composable
private fun TextButton(text: String, onLongClick: (() -> Unit)? = null, onClick: () -> Unit) {
  BasicText(
    text = text,
    modifier = Modifier
      .background(Color(0xFFBBDEFB))
      .combinedClickable(onLongClick = onLongClick, onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 14.dp),
  )
}

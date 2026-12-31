package chat.simplex.common.views.vibe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chat.simplex.common.views.helpers.openUriCatching
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

private const val GITHUB = "https://github.com/blackshadowde"
private const val MARK_MS = 3300

private val Bubble = PathParser().parsePathString("M182 167H331A73 76.5 0 0 1 331 320H181L134 344L144 306A76 76 0 0 1 182 167Z").toPath()

/** Light from the middle that fades out only at the edges, however wide the card is. */
private class Glow(private val middle: Color, private val edge: Color) : ShaderBrush() {
  override fun createShader(size: Size) = RadialGradientShader(Offset(size.width / 2, size.height * 0.42f), size.maxDimension * 0.7f, listOf(middle, edge))
}

private fun part(ms: Float, from: Int, long: Int) = ((ms - from) / long).coerceIn(0f, 1f)

/** Grows in, goes a touch too far and settles. */
private fun pop(x: Float) = if (x <= 0f || x >= 1f) x else 1f - 2f.pow(-9f * x) * cos(x * 7.6f) * (1f - x)

/** The bubble types, then its lock closes. At 1 it is the mark at rest. */
private fun DrawScope.bubbleMark(progress: Float, body: Color, dots: Color, badge: Color, lock: Color) {
  val ms = progress * MARK_MS
  withTransform({
    scale(size.width / 320f, size.width / 320f, Offset.Zero)
    translate(-96f, -96f)
  }) {
    val grown = pop(part(ms, 100, 900))
    if (grown > 0f) scale(grown, Offset(134f, 344f)) {
      drawPath(Bubble, body)
      for (i in 0..2) {
        val hop = (ms - 1050 - i * 110) / 520
        val up = if (hop > 0f && hop < 2f) abs(sin(hop * PI.toFloat())) * 18f else 0f
        drawCircle(dots, 21.5f * pop(part(ms, 420 + i * 90, 600)), Offset(181f + 67f * i, 240f - up))
      }
    }
    val locked = pop(part(ms, 2250, 700))
    if (locked > 0f) scale(locked, Offset(371f, 289f)) {
      val y = -9f * (1f - FastOutSlowInEasing.transform(part(ms, 2700, 320)))
      drawCircle(badge, if (lock == body) 41f else 35f, Offset(371f, 289f))
      drawArc(lock, 180f, 180f, false, Offset(360f, 267.5f + y), Size(22f, 22f), style = Stroke(6.5f))
      for (x in listOf(360f, 382f)) drawLine(lock, Offset(x, 278f + y), Offset(x, 289f + y), 6.5f)
      drawRoundRect(lock, Offset(355f, 286f), Size(32f, 25f), CornerRadius(6f))
      drawCircle(badge, 4f, Offset(371f, 297.5f))
    }
  }
}

/** Credits: Vibe X's mark in motion, who made it, and all it is built on, set like the credits of a film. */
object VibeCredits {
  private class Credit(val role: String, val name: String, val note: String?, val link: String?)

  private val roll = listOf(
    Credit("Built on", "SimpleX Chat", "GNU AGPL v3. SimpleX Chat Ltd", "https://github.com/simplex-chat/simplex-chat"),
    Credit("Look and motion", "Keepr", "GNU AGPL v3. blackshadowde", "https://github.com/blackshadowde/Keepr"),
    Credit("Calls", "WebRTC", "BSD License. The WebRTC project authors", "https://webrtc.org"),
    Credit("Interface", "Compose Multiplatform", "Apache License 2.0. JetBrains and Google", "https://www.jetbrains.com/compose-multiplatform/"),
    Credit("Animated emoji", "Noto Animated Emoji", "CC BY 4.0. Google", "https://googlefonts.github.io/noto-emoji-animation/"),
    Credit("Support team", "A.Gowthami", null, null),
  )

  fun show() {
    VibeSheets.show(maxHeight = 0.9f) { _ -> Content() }
  }

  @Composable
  private fun Content() {
    val uri = LocalUriHandler.current
    val muted = VibeColors.onVariant()
    val ink = VibeColors.onSurface()
    val page = VibeColors.surface()
    Column(
      Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 20.dp).navigationBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Column(Modifier.widthIn(max = 460.dp).fillMaxWidth()) {
        Hero()
        Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 26.dp), verticalAlignment = Alignment.CenterVertically) {
          Column(Modifier.weight(1f)) {
            Text("Designed and built by", fontSize = 13.sp, color = muted)
            Text("Ashish", fontSize = 32.sp, lineHeight = 37.sp, letterSpacing = (-0.8).sp, fontWeight = FontWeight.Bold, color = ink)
          }
          Row(
            Modifier.clip(CircleShape).background(ink).clickable { uri.openUriCatching(GITHUB) }.padding(start = 16.dp, end = 13.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
          ) {
            Text("blackshadowde", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = page)
            Canvas(Modifier.size(9.dp)) {
              val pen = 1.7.dp.toPx()
              drawLine(page, Offset(0f, size.height), Offset(size.width, 0f), pen, StrokeCap.Round)
              drawLine(page, Offset(size.width * 0.15f, 0f), Offset(size.width, 0f), pen, StrokeCap.Round)
              drawLine(page, Offset(size.width, 0f), Offset(size.width, size.height * 0.85f), pen, StrokeCap.Round)
            }
          }
        }
        for (c in roll) {
          Row(
            Modifier.fillMaxWidth().clickable(enabled = c.link != null) { c.link?.let { uri.openUriCatching(it) } }.padding(horizontal = 24.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            Text(c.role, Modifier.weight(38f), fontSize = 12.5.sp, lineHeight = 19.sp, color = muted, textAlign = TextAlign.End)
            Column(Modifier.weight(62f)) {
              Text(c.name, fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold, color = ink)
              if (c.note != null) Text(c.note, fontSize = 12.sp, lineHeight = 17.sp, color = muted)
            }
          }
        }
        Text("More from Ashish", Modifier.padding(start = 24.dp, end = 24.dp, top = 26.dp, bottom = 10.dp), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ink)
        Column(
          Modifier.padding(horizontal = 24.dp).size(104.dp, 112.dp).clip(RoundedCornerShape(22.dp)).background(Glow(Color(0xFF3A4CC9), Color(0xFF10123C)))
            .clickable { uri.openUriCatching("https://get-keepr.github.io") },
          verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Canvas(Modifier.size(62.dp)) { bubbleMark(1f, Color(0xFFEEF1FF), Color(0xFF2A5BEA), Color(0xFF2F62F0), Color.White) }
          Text("Keepr", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }
        Text(
          "Vibe X is free software under the GNU AGPL v3, like SimpleX Chat. It is not made by or affiliated with SimpleX Chat Ltd or Discord.",
          Modifier.padding(start = 24.dp, end = 24.dp, top = 26.dp), fontSize = 12.sp, lineHeight = 17.sp, color = muted
        )
      }
    }
  }

  /** A tap plays the mark again. */
  @Composable
  private fun Hero() {
    val play = remember { Animatable(0f) }
    var round by remember { mutableStateOf(0) }
    LaunchedEffect(round) {
      play.snapTo(0f)
      play.animateTo(1f, tween(MARK_MS, easing = LinearEasing))
    }
    Box(
      Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp).fillMaxWidth().height(200.dp).clip(RoundedCornerShape(28.dp))
        .background(Glow(Color.White, Color(0xFFD5E1FF))).clickable { round++ }
    ) {
      Canvas(Modifier.align(Alignment.TopCenter).padding(top = 20.dp).size(132.dp)) {
        bubbleMark(play.value, Color(0xFF1F6BFF), Color.White, Color(0xFFF3F6FF), Color(0xFF1F6BFF))
      }
      Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 18.dp, vertical = 13.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text("Vibe X", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF10131F))
        Text("Private chat", fontSize = 12.5.sp, color = Color(0xFF10131F).copy(alpha = 0.7f))
      }
    }
  }
}

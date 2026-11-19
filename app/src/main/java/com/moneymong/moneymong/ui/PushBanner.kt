package com.moneymong.moneymong.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.moneymong.moneymong.design_system.theme.Body3
import com.moneymong.moneymong.design_system.theme.Body4
import com.moneymong.moneymong.design_system.theme.Gray06
import com.moneymong.moneymong.design_system.theme.Gray10
import com.moneymong.moneymong.design_system.theme.White
import com.moneymong.moneymong.push.PushMessage

/**
 * 포그라운드에서 받은 알림을 화면 상단에 잠깐 보여준다.
 * 탭해도 아무 동작 없음. 위로 밀면 닫힌다.
 * TODO(디자인): 시안을 받으면 스타일 교체
 */
@Composable
fun PushBanner(
    message: PushMessage?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 사라지는 애니메이션 동안 마지막 내용을 유지한다
    var lastMessage by remember { mutableStateOf(message) }
    if (message != null) lastMessage = message
    val dismissThresholdPx = with(LocalDensity.current) { 40.dp.toPx() }

    AnimatedVisibility(
        modifier = modifier,
        visible = message != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
    ) {
        val shown = lastMessage ?: return@AnimatedVisibility
        var dragAmount by remember { mutableStateOf(0f) }
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth()
                .shadow(elevation = 8.dp, shape = RoundedCornerShape(12.dp))
                .background(color = White, shape = RoundedCornerShape(12.dp))
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { dragAmount = 0f },
                        onVerticalDrag = { _, delta -> dragAmount += delta },
                        onDragEnd = { if (dragAmount < -dismissThresholdPx) onDismiss() },
                    )
                }
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = shown.title,
                style = Body4,
                color = Gray10,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = shown.body,
                style = Body3,
                color = Gray06,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

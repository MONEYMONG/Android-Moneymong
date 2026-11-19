package com.moneymong.moneymong.home.notification

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.moneymong.moneymong.design_system.component.bottomSheet.MDSBottomSheet
import com.moneymong.moneymong.design_system.component.button.MDSButton
import com.moneymong.moneymong.design_system.component.button.MDSButtonType
import com.moneymong.moneymong.design_system.theme.Body3
import com.moneymong.moneymong.design_system.theme.Gray06
import com.moneymong.moneymong.design_system.theme.Gray10
import com.moneymong.moneymong.design_system.theme.Heading2

/** TODO(디자인): 문구·레이아웃은 임시. 시안을 받으면 교체 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NotificationPromptBottomSheet(
    onAllowClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    MDSBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Text(text = "장부 소식을 알려드릴게요", style = Heading2, color = Gray10)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "중요한 소식이 생기면 알림으로 바로 알려드려요.", style = Body3, color = Gray06)
            Spacer(modifier = Modifier.height(24.dp))
            MDSButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onAllowClick,
                text = "알림 받기",
            )
            Spacer(modifier = Modifier.height(8.dp))
            MDSButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onDismiss,
                text = "나중에",
                type = MDSButtonType.NEGATIVE,
            )
        }
    }
}

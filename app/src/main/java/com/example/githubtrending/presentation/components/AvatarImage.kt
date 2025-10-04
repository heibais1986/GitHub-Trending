package com.example.githubtrending.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.githubtrending.R

/**
 * 用户头像组件，使用Coil进行图片加载和缓存
 * 
 * @param avatarUrl 头像图片URL
 * @param contentDescription 无障碍描述
 * @param size 头像大小
 * @param modifier 修饰符
 */
@Composable
fun AvatarImage(
    avatarUrl: String?,
    contentDescription: String? = null,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (!avatarUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(avatarUrl)
                    .crossfade(true) // 淡入淡出动画
                    .build(),
                contentDescription = contentDescription,
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,
                fallback = null, // 使用下面的默认图标作为fallback
                error = null // 使用下面的默认图标作为error
            )
        } else {
            // 默认头像图标
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = contentDescription,
                modifier = Modifier.size(size * 0.6f),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 带占位符的头像组件，在加载失败时显示默认图标
 */
@Composable
fun AvatarImageWithPlaceholder(
    avatarUrl: String?,
    contentDescription: String? = null,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(avatarUrl)
            .crossfade(true)
            .placeholder(android.R.drawable.ic_menu_gallery) // 加载中占位符
            .error(android.R.drawable.ic_menu_report_image) // 错误占位符
            .fallback(android.R.drawable.ic_menu_gallery) // 空URL占位符
            .build(),
        contentDescription = contentDescription,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentScale = ContentScale.Crop
    )
}
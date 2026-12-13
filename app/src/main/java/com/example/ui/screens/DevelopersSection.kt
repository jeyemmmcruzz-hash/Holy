package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.preferences.UserPreferences
import com.example.ui.components.SectionEyebrow
import com.example.ui.theme.DiscordBadgeBg
import com.example.ui.theme.DiscordBannerBottom
import com.example.ui.theme.DiscordBannerTop
import com.example.ui.theme.DiscordCardBg
import com.example.ui.theme.DiscordOnlineGreen
import com.example.ui.theme.DiscordSurface
import com.example.ui.theme.DiscordVerifiedBlue
import java.io.File

@Composable
fun DevelopersSection(
    preferences: UserPreferences = UserPreferences(),
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current

    fun openSocialLink(url: String) {
        if (url.isBlank()) {
            Toast.makeText(context, "No profile link configured", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            uriHandler.openUri(url)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
        }
    }

    val devPhotoFile = preferences.developerPhotoPath
        .takeIf { it.isNotBlank() }
        ?.let { File(it) }
        ?.takeIf { it.exists() }

    Column(modifier = modifier.fillMaxWidth()) {
        SectionEyebrow(
            title = stringResource(R.string.developers_title),
            subtitle = "Built with Faith & Craft"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(DiscordSurface)
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(DiscordBannerTop, DiscordBannerBottom)
                        )
                    )
            ) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Developer",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.95f)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .offset(y = (-36).dp)
                        .size(76.dp)
                ) {
                    if (devPhotoFile != null) {
                        AsyncImage(
                            model = devPhotoFile,
                            contentDescription = "${preferences.developerName} developer avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .border(5.dp, DiscordSurface, CircleShape)
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_dev_avatar_1797132480901),
                            contentDescription = "${preferences.developerName} developer avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .border(5.dp, DiscordSurface, CircleShape)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(DiscordOnlineGreen)
                            .border(3.5.dp, DiscordSurface, CircleShape)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .offset(y = (-14).dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DiscordCardBg)
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = preferences.developerName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Verified Developer Badge",
                        tint = DiscordVerifiedBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(DiscordBadgeBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "DEV",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = DiscordVerifiedBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = preferences.developerRole,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB5BAC1)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "CONNECT ON SOCIAL MEDIA",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = Color(0xFF949BA4)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SocialLinkButton(
                        label = "Instagram",
                        icon = Icons.Rounded.CameraAlt,
                        accentColor = Color(0xFFE1306C),
                        onClick = { openSocialLink(preferences.developerInstagramUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dev_instagram_link")
                    )
                    SocialLinkButton(
                        label = "TikTok",
                        icon = Icons.Rounded.MusicNote,
                        accentColor = Color(0xFF25F4EE),
                        onClick = { openSocialLink(preferences.developerTiktokUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dev_tiktok_link")
                    )
                    SocialLinkButton(
                        label = "Facebook",
                        icon = Icons.Rounded.Public,
                        accentColor = Color(0xFF1877F2),
                        onClick = { openSocialLink(preferences.developerFacebookUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dev_facebook_link")
                    )
                }
            }
        }
    }
}

@Composable
private fun SocialLinkButton(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(DiscordBadgeBg)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "$label profile",
            tint = accentColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            maxLines = 1
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            tint = Color(0xFF949BA4),
            modifier = Modifier.size(12.dp)
        )
    }
}

package com.route.ecommercec20.features.commerce.presentation.home.sections_factory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.route.ecommercec20.R
import com.route.ecommercec20.core.composobles.shimmer.shimmerEffect
import com.route.ecommercec20.features.commerce.domain.enitites.HomeSection

class BannersHomeFactoryImpl(
    private val onBannerClick: (index: Int) -> Unit = {},
    private val onRetryClick: () -> Unit = {},
) : HomeSectionsFactory<HomeSection.BannersSection> {
    override val sectionClass = HomeSection.BannersSection::class.java

    @Composable
    override fun BuildSuccess(section: HomeSection.BannersSection?) {
        val banners = section?.data.orEmpty()
        if (banners.isEmpty()) return

        val pagerState = rememberPagerState(pageCount = { banners.size })
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) { index ->
            Image(
                painter = painterResource(id = banners[index]),
                contentDescription = stringResource(id = R.string.cd_home_banner, index + 1),
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f)
                    .clip(MaterialTheme.shapes.large)
                    .clickable { onBannerClick(index) }
                    .testTag("home_banner_$index"),
            )
        }
    }

    @Composable
    override fun BuildError(section: HomeSection.BannersSection?) {
        HomeSectionErrorCard(
            onRetryClick = onRetryClick,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }

    @Composable
    override fun BuildLoading(section: HomeSection.BannersSection?) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .aspectRatio(2f)
                .clip(MaterialTheme.shapes.large)
                .shimmerEffect(),
        )
    }
}

@Composable
internal fun HomeSectionErrorCard(
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(id = R.string.home_section_error),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            )
            TextButton(onClick = onRetryClick) {
                Text(
                    text = stringResource(id = R.string.common_retry),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

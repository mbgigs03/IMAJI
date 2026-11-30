package com.learn.imajireborn.ui.foundation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.learn.imajireborn.ui.components.ImajiCard
import com.learn.imajireborn.ui.components.ImajiPrimaryButton
import com.learn.imajireborn.ui.components.ImajiSectionTitle
import com.learn.imajireborn.ui.theme.BlueprintBlue
import com.learn.imajireborn.ui.theme.ImajiTheme
import com.learn.imajireborn.ui.theme.Ink

@Composable
fun ImajiFoundationPreview() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column {
            Text(
                text = "IMAJI",
                color = BlueprintBlue,
                style = MaterialTheme.typography.labelLarge
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Create your own masterpiece.",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Belajar menggambar dengan pengalaman "
                    + "interaktif berbasis Augmented Reality.",
                color = Ink,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        ImajiCard {
            ImajiSectionTitle("Mulai Berkarya")

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Pilih referensi, ikuti panduan, "
                    + "dan gambar langsung pada kertasmu.",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(18.dp))

            ImajiPrimaryButton(
                text = "Mulai Menggambar",
                onClick = {
                    // Aksi akan dihubungkan ke navigasi
                }
            )
        }

        ImajiCard {
            Text(
                text = "LEARNING EXPERIENCE",
                color = BlueprintBlue,
                style = MaterialTheme.typography.labelLarge
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Guided Learning & Free Learning",
                color = Ink,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Imaji Design System"
)
@Composable
private fun ImajiFoundationPreviewScreen() {
    ImajiTheme {
        ImajiFoundationPreview()
    }
}
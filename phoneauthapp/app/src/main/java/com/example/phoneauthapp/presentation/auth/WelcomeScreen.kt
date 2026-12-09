package com.example.phoneauthapp.presentation.auth

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.phoneauthapp.R

@Composable
fun WelcomeScreen(
    onGetStartedClick: () -> Unit // Loginga yoki Onboarding seriyasidagi keyingi ekranga o'tish uchun
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp), // Umumiy padding
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. Yuqori qism (Grafik)
        OnboardingGraphic(
            modifier = Modifier
                .weight(1f) // Bo'sh joyning ko'p qismini egallaydi
                .fillMaxWidth()
                .padding(top = 64.dp)
        )

        // 2. Kontent qismi
        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OnboardingContent()
            Spacer(Modifier.height(48.dp))

            // 3. Tugma
            GetStartedButton(onGetStartedClick = onGetStartedClick)
        }
    }
}

// --- Yordamchi Composable'lar ---

@Composable
fun OnboardingGraphic(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Dizayndagi kompyuter oldida o'tirgan odam rasmini qo'shing

        // Agar sizda shunga o'xshash rasm bo'lsa, uni ishlatishingiz mumkin:
        Image(
            painter = painterResource(id = R.drawable.icon), // Rasmni o'zgartiring!
            contentDescription = "Find a Perfect Job Match Illustration",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxHeight(0.8f) // Yuqori maydonning 80% qismini egallaydi
                .aspectRatio(1f, matchHeightConstraintsFirst = false)
                .clip(RoundedCornerShape(12.dp)) // Kvadrat nisbatini saqlaydi
            .background(Color.Transparent),


        )
    }
}

@Composable
fun OnboardingContent() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Ilovadagi kichik grafik
        // Hozircha uni joylash turgan joyini bo'sh qoldiramiz, dizaynda yuqorida turibdi

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Find a Perfect\nJob Match",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            color = Color.Black,
            lineHeight = 40.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Finding your dream job is more easier\nand faster with JobHub",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            color = Color.Gray,
            lineHeight = 24.sp
        )
    }
}


@Composable
fun GetStartedButton(onGetStartedClick: () -> Unit) {
    Button(
        onClick = onGetStartedClick,
        modifier = Modifier
            .fillMaxWidth(0.7f) // Tugmani biroz torroq qilamiz (dizaynga o'xshash)
            .height(55.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Let's Get Started", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(8.dp))
            // Tugma ichidagi o'ngga yo'naltirilgan strelka ikonkasini qo'shing
            Icon(
                // Placeholder o'rniga haqiqiy strelka ikonkasi kerak
                Icons.Default.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
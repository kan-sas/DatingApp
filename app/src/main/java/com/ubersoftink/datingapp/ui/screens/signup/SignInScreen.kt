package com.ubersoftink.datingapp.ui.screens.signup

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.ubersoftink.datingapp.R

@Composable
fun SignInScreen(
    modifier: Modifier = Modifier,
    enterByPhoneNumberButton: () -> Unit,
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        SignUpContent(
            enterByPhoneNumberButton = enterByPhoneNumberButton,
            topText = stringResource(R.string.sign_in_to_continue),
            middleText = stringResource(R.string.or_sign_in_with),
        )
    }
}
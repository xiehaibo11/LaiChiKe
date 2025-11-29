package com.lai.chike.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.lai.chike.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel()
) {
    val state by authViewModel.state.collectAsState()

    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordLogin by remember { mutableStateOf(false) }
    var isRegister by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    var countdown by remember { mutableStateOf(0) }

    // 倒计时效果
    LaunchedEffect(countdown) {
        if (countdown > 0) {
            delay(1000)
            countdown -= 1
        }
    }

    // 验证码发送成功
    LaunchedEffect(state.codeSent) {
        if (state.codeSent) {
            countdown = 60
        }
    }

    // 登录成功后跳转
    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) {
            navController.navigate("home") {
                popUpTo("login") { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF667EEA),
                        Color(0xFF764BA2)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(80.dp))

            // Logo 和标题
            Text(
                text = "来吃客",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "发现身边好生活",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(60.dp))

            // 登录卡片
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    // 标题切换
                    Text(
                        text = if (isRegister) "注册账号" else "欢迎登录",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF333333)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // 手机号输入
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { if (it.length <= 11) phone = it },
                        label = { Text("手机号") },
                        placeholder = { Text("请输入手机号") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF667EEA),
                            cursorColor = Color(0xFF667EEA)
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isPasswordLogin && !isRegister) {
                        // 密码登录
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("密码") },
                            placeholder = { Text("请输入密码") },
                            singleLine = true,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = null
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF667EEA),
                                cursorColor = Color(0xFF667EEA)
                            )
                        )
                    } else {
                        // 验证码登录/注册
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = code,
                                onValueChange = { if (it.length <= 6) code = it },
                                label = { Text("验证码") },
                                placeholder = { Text("请输入验证码") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF667EEA),
                                    cursorColor = Color(0xFF667EEA)
                                )
                            )

                            Button(
                                onClick = {
                                    if (phone.length == 11 && countdown == 0) {
                                        authViewModel.sendCode(phone)
                                    }
                                },
                                enabled = phone.length == 11 && countdown == 0 && !state.isLoading,
                                modifier = Modifier
                                    .height(56.dp)
                                    .padding(top = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF667EEA)
                                )
                            ) {
                                Text(
                                    if (countdown > 0) "${countdown}s" else "获取验证码",
                                    fontSize = 14.sp
                                )
                            }
                        }

                        // 注册时需要设置密码
                        if (isRegister) {
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("设置密码") },
                                placeholder = { Text("请设置6-20位密码") },
                                singleLine = true,
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = null
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF667EEA),
                                    cursorColor = Color(0xFF667EEA)
                                )
                            )
                        }
                    }

                    // 错误提示
                    state.error?.let { error ->
                        Text(
                            text = error,
                            color = Color.Red,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    // 开发环境显示验证码
                    state.codeMessage?.let { msg ->
                        if (msg.length == 6) {
                            Text(
                                text = "开发环境验证码: $msg",
                                color = Color(0xFF667EEA),
                                fontSize = 14.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // 登录/注册按钮
                    Button(
                        onClick = {
                            when {
                                isRegister -> authViewModel.register(phone, code, password)
                                isPasswordLogin -> authViewModel.loginByPassword(phone, password)
                                else -> authViewModel.loginByPhone(phone, code)
                            }
                        },
                        enabled = !state.isLoading && phone.length == 11 &&
                                (if (isPasswordLogin && !isRegister) password.length >= 6 else code.length == 6) &&
                                (!isRegister || password.length >= 6),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF667EEA)
                        ),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White
                            )
                        } else {
                            Text(
                                text = if (isRegister) "注册" else "登录",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 切换登录方式
                    if (!isRegister) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isPasswordLogin) "验证码登录" else "密码登录",
                                color = Color(0xFF667EEA),
                                fontSize = 14.sp,
                                modifier = Modifier.clickable {
                                    isPasswordLogin = !isPasswordLogin
                                    authViewModel.clearError()
                                }
                            )
                            Text(
                                text = "注册账号",
                                color = Color(0xFF667EEA),
                                fontSize = 14.sp,
                                modifier = Modifier.clickable {
                                    isRegister = true
                                    isPasswordLogin = false
                                    authViewModel.clearError()
                                }
                            )
                        }
                    } else {
                        Text(
                            text = "已有账号？去登录",
                            color = Color(0xFF667EEA),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isRegister = false
                                    authViewModel.clearError()
                                }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // 用户协议
            Text(
                text = "登录即表示同意《用户协议》和《隐私政策》",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }
    }
}

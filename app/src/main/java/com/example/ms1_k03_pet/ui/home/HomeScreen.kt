package com.example.ms1_k03_pet.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ms1_k03_pet.R
import com.example.ms1_k03_pet.data.model.Family

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onProfileClick: () -> Unit,
    onCreateFamilyClick: () -> Unit
) {
    val user by viewModel.user.collectAsState()
    val myFamilies by viewModel.myFamilies.collectAsState()
    val discoverFamilies by viewModel.discoverFamilies.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Nimons360",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp
                    )
                },
                actions = {
                    IconButton(onClick = onProfileClick) {
                        UserAvatar(initial = user?.fullName ?: "U", size = 36.dp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateFamilyClick,
                containerColor = colorResource(id = R.color.pink_primary),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Family")
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colorResource(id = R.color.pink_primary))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .background(Color(0xFFFAFAFA))
            ) {
                item {
                    SectionTitle("MY FAMILIES")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(myFamilies) { family ->
                            MyFamilyCard(family)
                        }
                    }
                }

                item {
                    SectionTitle("DISCOVER FAMILIES")
                }

                items(discoverFamilies) { family ->
                    DiscoverFamilyItem(family)
                }
            }
        }
    }
}

@Composable
fun UserAvatar(initial: String, size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .background(colorResource(id = R.color.pink_primary), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial.take(1).uppercase(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.4).sp
        )
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(16.dp),
        fontWeight = FontWeight.ExtraBold,
        fontSize = 14.sp,
        color = Color.Gray
    )
}

@Composable
fun MyFamilyCard(family: Family) {
    Card(
        modifier = Modifier.width(160.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(colorResource(id = R.color.pink_light), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(model = family.iconUrl, contentDescription = null, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = family.name, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(text = "${family.members?.size ?: 0} members", fontSize = 12.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(8.dp))
            Row {
                family.members?.take(3)?.forEach { member ->
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .border(1.dp, Color.White, CircleShape)
                            .background(colorResource(id = R.color.pink_primary), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(member.fullName.take(1).uppercase(), color = Color.White, fontSize = 8.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun DiscoverFamilyItem(family: Family) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = family.iconUrl,
            contentDescription = null,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(text = family.name, fontWeight = FontWeight.Bold)
            Text(text = "Public Family", fontSize = 12.sp, color = Color.Gray)
        }
        Button(
            onClick = { /* Join Logic */ },
            colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.pink_light)),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
            modifier = Modifier.height(32.dp)
        ) {
            Text("Join", color = colorResource(id = R.color.pink_primary), fontSize = 12.sp)
        }
    }
}
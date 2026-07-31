package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NoteEntity
import com.example.ui.BodhikijViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreceptsScreen(
    viewModel: BodhikijViewModel
) {
    val fontSizeScale by viewModel.fontSizeScale.collectAsState()
    val preceptLogs by viewModel.preceptLogs.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val context = LocalContext.current

    val todayLog = preceptLogs.firstOrNull()

    var preceptCount by remember(todayLog) { mutableStateOf(todayLog?.preceptCount ?: 5) }
    var p1 by remember(todayLog) { mutableStateOf(todayLog?.p1Kept ?: true) }
    var p2 by remember(todayLog) { mutableStateOf(todayLog?.p2Kept ?: true) }
    var p3 by remember(todayLog) { mutableStateOf(todayLog?.p3Kept ?: true) }
    var p4 by remember(todayLog) { mutableStateOf(todayLog?.p4Kept ?: true) }
    var p5 by remember(todayLog) { mutableStateOf(todayLog?.p5Kept ?: true) }
    var p6 by remember(todayLog) { mutableStateOf(todayLog?.p6Kept ?: true) }
    var p7 by remember(todayLog) { mutableStateOf(todayLog?.p7Kept ?: true) }
    var p8 by remember(todayLog) { mutableStateOf(todayLog?.p8Kept ?: true) }

    var journalText by remember { mutableStateOf("") }
    var noteTitleText by remember { mutableStateOf("") }
    var noteContentText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Pali Chant Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ศีลนำสู่นิพพาน (อานิสงส์แห่งศีล)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        IconButton(
                            onClick = {
                                val text = "สิเลนะ สุคติง ยันติ. สิเลนะ โภคสัมปทา. สิเลนะ นิพพุติง ยันติ. ตัสมา สีลัง วิโสธเย. บุคคลจะไปสู่สุคติเพราะศีล จะถึงพร้อมด้วยโภคทรัพย์เพราะศีล จะไปสู่พระนิพพานเพราะศีล เพราะฉะนั้นพึงชำระศีลให้บริสุทธิ์เถิด"
                                viewModel.speakText(text)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "สวดคาถาด้วยเสียงอ่าน",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "สิเลนะ สุคติง ยันติ, สิเลนะ โภคสัมปทา, สิเลนะ นิพพุติง ยันติ, ตัสมา สีลัง วิโสธเยฯ",
                        fontSize = (18 * fontSizeScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        lineHeight = (26 * fontSizeScale).sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "• สิเลนะ สุคติง ยันติ : บุคคลจะไปสู่สุคติ (ภพภูมิที่ดี) ได้ ก็เพราะศีล",
                            fontSize = (14 * fontSizeScale).sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "• สิเลนะ โภคสัมปทา : บุคคลจะถึงพร้อมด้วยโภคทรัพย์ (ความมั่งคั่งแห่งอริยทรัพย์) ได้ ก็เพราะศีล",
                            fontSize = (14 * fontSizeScale).sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "• สิเลนะ นิพพุติง ยันติ : บุคคลจะไปสู่พระนิพพาน (ความดับเย็นจากกิเลส) ได้ ก็เพราะศีล",
                            fontSize = (14 * fontSizeScale).sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "• ตัสมา สีลัง วิโสธเย : เพราะฉะนั้น พึงชำระศีลให้หมดจดสะอาดบริสุทธิ์เถิด",
                            fontSize = (14 * fontSizeScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Daily Precept Checklist Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "บันทึกการสำรวจศีลประจำวัน",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        SingleChoiceSegmentedButtonRow {
                            SegmentedButton(
                                selected = preceptCount == 5,
                                onClick = { preceptCount = 5 },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                            ) {
                                Text("ศีล ๕")
                            }
                            SegmentedButton(
                                selected = preceptCount == 8,
                                onClick = { preceptCount = 8 },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                            ) {
                                Text("ศีล ๘")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    PreceptCheckboxRow("๑. เว้นจากการเบียดเบียนชีวิต (ปาณาติปาตา)", p1) { p1 = it }
                    PreceptCheckboxRow("๒. เว้นจากการเอาของที่เขาไม่ได้ให้ (อทินนาทานา)", p2) { p2 = it }
                    PreceptCheckboxRow("๓. เว้นจากการผิดประเวณี/เมถุน (กาเมสุมิจฉาจารา)", p3) { p3 = it }
                    PreceptCheckboxRow("๔. เว้นจากการพูดเท็จ มุสา ส่อเสียด (มุสาวาทา)", p4) { p4 = it }
                    PreceptCheckboxRow("๕. เว้นจากสิ่งเสพติด สุรา ยาเสพติด (สุราเมรยมัชชะ)", p5) { p5 = it }

                    if (preceptCount == 8) {
                        PreceptCheckboxRow("๖. เว้นจากการบริโภคอาหารวิกาล (วิกาลโภชนา)", p6) { p6 = it }
                        PreceptCheckboxRow("๗. เว้นจากการประทินผิว ดนตรี ดูการละเล่น (นัจจคีตะ)", p7) { p7 = it }
                        PreceptCheckboxRow("๘. เว้นจากที่นอนสูงใหญ่หรูหรา (อุจจาสยนะ)", p8) { p8 = it }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            viewModel.updateTodayPrecept(
                                preceptCount = preceptCount,
                                p1 = p1, p2 = p2, p3 = p3, p4 = p4, p5 = p5,
                                p6 = p6, p7 = p7, p8 = p8,
                                reflectionText = journalText
                            )
                            Toast.makeText(context, "บันทึกศีลในเครื่อง & ซิงค์ Firebase Cloud เรียบร้อย", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("บันทึกศีลประจำวัน")
                    }
                }
            }
        }

        // Reflection Journal Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "เขียนบันทึกข้อคิดจิตตปัญญา (สมุดบันทึกส่วนตัว)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = noteTitleText,
                        onValueChange = { noteTitleText = it },
                        label = { Text("หัวข้อบันทึกข้อคิด") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = noteContentText,
                        onValueChange = { noteContentText = it },
                        label = { Text("รายละเอียดสัจธรรมการปฏิบัติประจำวัน...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (noteTitleText.isNotBlank() && noteContentText.isNotBlank()) {
                                viewModel.addNote(noteTitleText, noteContentText)
                                noteTitleText = ""
                                noteContentText = ""
                                Toast.makeText(context, "บันทึกข้อคิดในเครื่อง & ซิงค์ Firebase Cloud เรียบร้อย", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = noteTitleText.isNotBlank() && noteContentText.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("บันทึกข้อคิดลงคลัง")
                    }
                }
            }
        }

        // Saved Notes Section
        if (notes.isNotEmpty()) {
            item {
                Text(
                    text = "บันทึกข้อคิดที่เคยบันทึกไว้ (${notes.size} รายการ)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            items(notes) { note ->
                SavedNoteItemCard(
                    note = note,
                    onDelete = { viewModel.deleteNote(note) }
                )
            }
        }
    }
}

@Composable
fun PreceptCheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun SavedNoteItemCard(
    note: NoteEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "ลบ",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

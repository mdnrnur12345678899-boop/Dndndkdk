package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Face3
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import com.example.core.PpCategory
import com.example.core.PreparedPpPhoto

internal enum class AutoPpPhase {
    LOADING_PHOTO,
    SELECTING_ON_PROFILE,
    UPLOADING_PHOTO,
    DONE,
    ERROR
}

internal data class AutoPpUploadState(
    val category: PpCategory,
    val photo: PreparedPpPhoto? = null,
    val phase: AutoPpPhase = AutoPpPhase.LOADING_PHOTO,
    val statusText: String = "",
    val startedAtMs: Long = System.currentTimeMillis(),
    val fileInjectedAtMs: Long = 0L,
    val saveClickedAtMs: Long = 0L,
    val profileTriggerAttempts: Int = 0,
    val menuOptionClicked: Boolean = false,
    val submissionCount: Int = 0,
    val wizardSkipCount: Int = 0,
    val fallbackProfileTried: Boolean = false,
    val editProfileTried: Boolean = false
)

@Composable
internal fun PpAutoCategoryBar(
    uploadState: AutoPpUploadState?,
    onSelectCategory: (PpCategory) -> Unit
) {
    val isBusy = uploadState != null && (
        uploadState.phase == AutoPpPhase.LOADING_PHOTO ||
            uploadState.phase == AutoPpPhase.SELECTING_ON_PROFILE ||
            uploadState.phase == AutoPpPhase.UPLOADING_PHOTO
        )

    var showCategoryPopup by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Auto Upload PP (1,000 Photos / Category)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Button(
                    onClick = { showCategoryPopup = true },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("open_pp_category_popup")
                ) {
                    Text("Select PP Category", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }

            if (showCategoryPopup) {
                Popup(
                    alignment = Alignment.Center,
                    onDismissRequest = { showCategoryPopup = false }
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .padding(16.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Choose Profile Picture Category",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PpCategoryButton(
                                    category = PpCategory.MALE,
                                    icon = Icons.Filled.Face,
                                    accentColor = Color(0xFF2563EB),
                                    isSelected = uploadState?.category == PpCategory.MALE,
                                    enabled = true,
                                    testTag = "popup_pp_male",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        showCategoryPopup = false
                                        onSelectCategory(PpCategory.MALE)
                                    }
                                )
                                PpCategoryButton(
                                    category = PpCategory.FEMALE,
                                    icon = Icons.Filled.Face3,
                                    accentColor = Color(0xFFDB2777),
                                    isSelected = uploadState?.category == PpCategory.FEMALE,
                                    enabled = true,
                                    testTag = "popup_pp_female",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        showCategoryPopup = false
                                        onSelectCategory(PpCategory.FEMALE)
                                    }
                                )
                                PpCategoryButton(
                                    category = PpCategory.NATURE,
                                    icon = Icons.Filled.Landscape,
                                    accentColor = Color(0xFF059669),
                                    isSelected = uploadState?.category == PpCategory.NATURE,
                                    enabled = true,
                                    testTag = "popup_pp_nature",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        showCategoryPopup = false
                                        onSelectCategory(PpCategory.NATURE)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (uploadState != null) {
                PpAutoUploadStatusStrip(uploadState = uploadState)
            }
        }
    }
}

@Composable
private fun PpCategoryButton(
    category: PpCategory,
    icon: ImageVector,
    accentColor: Color,
    isSelected: Boolean,
    enabled: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) accentColor else accentColor.copy(alpha = 0.88f),
            contentColor = Color.White,
            disabledContainerColor = accentColor.copy(alpha = if (isSelected) 0.72f else 0.40f),
            disabledContentColor = Color.White.copy(alpha = 0.9f)
        ),
        modifier = modifier.testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = category.label,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = category.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PpAutoUploadStatusStrip(uploadState: AutoPpUploadState) {
    val previewBitmap = remember(uploadState.photo?.file?.absolutePath) {
        uploadState.photo?.file?.let { file ->
            runCatching { BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() }.getOrNull()
        }
    }

    val containerColor = when (uploadState.phase) {
        AutoPpPhase.DONE -> Color(0xFF10B981).copy(alpha = 0.14f)
        AutoPpPhase.ERROR -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (previewBitmap != null) {
                Image(
                    bitmap = previewBitmap,
                    contentDescription = "${uploadState.category.label} preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface)
                )
            } else {
                Box(
                    modifier = Modifier.size(34.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                val photoInfo = uploadState.photo
                Text(
                    text = if (photoInfo != null) {
                        "${uploadState.category.label} #${photoInfo.slotNumber}/${photoInfo.totalPoolSize} • ${photoInfo.sourceLabel}"
                    } else {
                        "Preparing ${uploadState.category.label} photo..."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = uploadState.statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            when (uploadState.phase) {
                AutoPpPhase.DONE -> Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Uploaded",
                    tint = Color(0xFF059669),
                    modifier = Modifier.size(20.dp)
                )
                AutoPpPhase.ERROR -> Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = "Upload Error",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
                else -> CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
            }
        }
    }
}

internal fun buildPpAutoUploadJs(
    photo: PreparedPpPhoto,
    state: AutoPpUploadState,
    nowMs: Long
): String {
    val slotKey = "${photo.category.name}_${photo.slotNumber}"
    val escapedBase64 = photo.base64Jpeg
        .replace("\\", "\\\\")
        .replace("'", "\\'")
        .replace("\n", "")
        .replace("\r", "")
    val elapsedSinceFile = if (state.fileInjectedAtMs > 0L) (nowMs - state.fileInjectedAtMs) else -1L
    val elapsedSinceSave = if (state.saveClickedAtMs > 0L) (nowMs - state.saveClickedAtMs) else -1L
    val hasFile = state.fileInjectedAtMs > 0L
    val menuClicked = state.menuOptionClicked
    val attempts = state.profileTriggerAttempts
    val wizardSkips = state.wizardSkipCount
    val fallbackTried = state.fallbackProfileTried
    val editTried = state.editProfileTried
    val elapsedSinceStart = nowMs - state.startedAtMs

    return """
        (function() {
            try {
                var bridge = window.RchubAccountToolBridge;
                if (!bridge) return;
                if (document.readyState === 'loading') return;

                var href = (window.location && window.location.href) ? window.location.href : '';
                var lowerHref = href.toLowerCase();
                var vw = window.innerWidth || document.documentElement.clientWidth || 360;
                var vh = window.innerHeight || document.documentElement.clientHeight || 640;

                if (lowerHref.indexOf('/checkpoint') !== -1 || lowerHref.indexOf('/login') !== -1) {
                    bridge.reportPpStage('checkpoint_error', 'please menual pp and 2fa this account has problem 🥲');
                    return;
                }

                var isMbasic = lowerHref.indexOf('mbasic.facebook.com') !== -1;
                var isMbasicPpPage = isMbasic && (
                    lowerHref.indexOf('profile_picture') !== -1 ||
                    lowerHref.indexOf('pic_upload') !== -1 ||
                    lowerHref.indexOf('edit_profile_picture') !== -1
                );

                var bodyTextFull = ((document.body && document.body.innerText) || '');
                if (bodyTextFull.replace(/\s+/g, '').length < 4) return;

                if (isMbasic && /browser.*not supported|use.*mobile site|switch to m\.facebook|update your browser/i.test(bodyTextFull)) {
                    bridge.reportPpStage('fallback_mfb_profile', 'Returning to mobile profile...');
                    return;
                }

                if (/enter.*code.*sent|sent via sms|we sent you a code|confirm your identity/i.test(bodyTextFull)) {
                    if (/whatsapp|হোয়াটসঅ্যাপ|limit|লিমিট|unavailable|not available/i.test(bodyTextFull)) {
                        bridge.reportPpStage('pp_not_available', 'this account 2fa not available');
                        return;
                    }
                    bridge.reportPpStage('pp_problem', 'please menual pp and 2fa this account has problem 🥲');
                    return;
                }

                function getActiveRoot() {
                    var dialogs = document.querySelectorAll('[role="dialog"]');
                    for (var di = dialogs.length - 1; di >= 0; di--) {
                        var dlg = dialogs[di];
                        var st = window.getComputedStyle(dlg);
                        if (st && st.display !== 'none' && st.visibility !== 'hidden') {
                            var r = dlg.getBoundingClientRect();
                            if (r.width > 120 && r.height > 80) return dlg;
                        }
                    }
                    return document;
                }
                var activeRoot = getActiveRoot();

                function isVisible(el) {
                    if (!el || !el.getBoundingClientRect) return false;
                    if (el.closest && el.closest('[aria-hidden="true"]')) return false;
                    var st = window.getComputedStyle(el);
                    if (!st || st.display === 'none' || st.visibility === 'hidden' || parseFloat(st.opacity || '1') <= 0.05) {
                        return false;
                    }
                    if (el.disabled || (el.getAttribute && el.getAttribute('aria-disabled') === 'true')) return false;
                    var rect = el.getBoundingClientRect();
                    if (rect.width < 6 || rect.height < 6) return false;
                    return true;
                }

                function getRectCenter(el) {
                    try {
                        var r0 = el.getBoundingClientRect();
                        if (r0.top < 12 || r0.bottom > vh - 12 || r0.left < 0 || r0.right > vw) {
                            el.scrollIntoView({ behavior: 'instant', block: 'center', inline: 'center' });
                        }
                    } catch (e) {}
                    var r = el.getBoundingClientRect();
                    var vv = window.visualViewport;
                    var vpW = (vv && vv.width) ? vv.width : vw;
                    var vpH = (vv && vv.height) ? vv.height : vh;
                    var vpOffX = (vv && vv.offsetLeft) ? vv.offsetLeft : 0;
                    var vpOffY = (vv && vv.offsetTop) ? vv.offsetTop : 0;

                    var px = r.left + r.width * 0.5;
                    var py = r.top + r.height * 0.5;
                    try {
                        var hit = document.elementFromPoint(px, py);
                        if (hit && hit !== el && !el.contains(hit) && !(hit.contains && hit.contains(el))) {
                            el.scrollIntoView({ behavior: 'instant', block: 'center', inline: 'center' });
                            r = el.getBoundingClientRect();
                            px = r.left + r.width * 0.5;
                            py = r.top + r.height * 0.5;
                        }
                    } catch (e) {}

                    return {
                        x: Math.max(0.03, Math.min(0.97, (px - vpOffX) / vpW)),
                        y: Math.max(0.03, Math.min(0.97, (py - vpOffY) / vpH)),
                        px: px,
                        py: py,
                        rect: r
                    };
                }

                function dispatchSyntheticClick(el) {
                    try {
                        var r = el.getBoundingClientRect();
                        var cx = r.left + r.width * 0.5;
                        var cy = r.top + r.height * 0.5;
                        if (window.PointerEvent) {
                            el.dispatchEvent(new PointerEvent('pointerdown', { bubbles: true, cancelable: true, clientX: cx, clientY: cy }));
                            el.dispatchEvent(new PointerEvent('pointerup', { bubbles: true, cancelable: true, clientX: cx, clientY: cy }));
                        }
                        el.dispatchEvent(new MouseEvent('mousedown', { bubbles: true, cancelable: true, clientX: cx, clientY: cy }));
                        el.dispatchEvent(new MouseEvent('mouseup', { bubbles: true, cancelable: true, clientX: cx, clientY: cy }));
                        el.click();
                    } catch (e) {
                        try { el.click(); } catch (e2) {}
                    }
                }

                window._rcPpActionTimes = window._rcPpActionTimes || {};
                window._rcPpActionCounts = window._rcPpActionCounts || {};
                var ppNowMs = Date.now();

                function canAttemptPp(stage, minMs) {
                    var last = window._rcPpActionTimes[stage] || 0;
                    if (ppNowMs - last < minMs) return false;
                    window._rcPpActionTimes[stage] = ppNowMs;
                    window._rcPpActionCounts[stage] = (window._rcPpActionCounts[stage] || 0) + 1;
                    return true;
                }

                function tapPpElement(stage, detail, el) {
                    var sc = getRectCenter(el);
                    var attempt = window._rcPpActionCounts[stage] || 1;
                    if (attempt >= 2) {
                        dispatchSyntheticClick(el);
                    }
                    try {
                        var hit = document.elementFromPoint(sc.px, sc.py);
                        if (hit && hit !== el && !el.contains(hit) && !(hit.contains && hit.contains(el))) {
                            dispatchSyntheticClick(el);
                        }
                    } catch (e) {}
                    bridge.requestNativeTap(stage, detail, sc.x, sc.y);
                }

                function getElLabel(el) {
                    return (
                        (el.getAttribute && (el.getAttribute('aria-label') || el.getAttribute('alt') || el.getAttribute('title'))) || ''
                    ) + ' ' + ((el.innerText || el.value || '') + '');
                }

                function getInteractiveElements(root) {
                    var r = root || activeRoot || document;
                    return r.querySelectorAll('button, input[type="submit"], a, [role="button"], [role="menuitem"], [role="link"], [tabindex="0"], [aria-label]');
                }

                function findClickableByRegex(regex, maxLen, excludeNav) {
                    var limit = maxLen || 60;
                    var roots = (activeRoot && activeRoot !== document) ? [activeRoot, document] : [document];
                    for (var ri = 0; ri < roots.length; ri++) {
                        var root = roots[ri];
                        var els = getInteractiveElements(root);
                        var best = null;
                        var bestArea = 999999999;
                        for (var i = 0; i < els.length; i++) {
                            var el = els[i];
                            if (!isVisible(el)) continue;
                            if (excludeNav && el.closest && el.closest('header, nav')) continue;
                            var txt = ((el.innerText || el.value || el.getAttribute('aria-label') || '') + '').replace(/\s+/g, ' ').trim();
                            if (!txt || txt.length > limit) continue;
                            if (regex.test(txt)) {
                                var r = el.getBoundingClientRect();
                                var area = r.width * r.height;
                                if (area < bestArea) {
                                    bestArea = area;
                                    best = el;
                                }
                            }
                        }
                        if (!best) {
                            var divs = root.querySelectorAll('div, span');
                            for (var j = 0; j < divs.length; j++) {
                                var d = divs[j];
                                if (!isVisible(d)) continue;
                                if (excludeNav && d.closest && d.closest('header, nav')) continue;
                                if (d.children && d.children.length > 3) continue;
                                var dt = ((d.innerText || d.getAttribute('aria-label') || '') + '').replace(/\s+/g, ' ').trim();
                                if (!dt || dt.length > limit) continue;
                                if (regex.test(dt)) {
                                    var dr = d.getBoundingClientRect();
                                    var da = dr.width * dr.height;
                                    if (dr.height >= 26 && dr.width >= 44 && da < bestArea) {
                                        bestArea = da;
                                        best = d;
                                    }
                                }
                            }
                        }
                        if (best) return best;
                    }
                    return null;
                }

                function makeDataTransfer() {
                    var b64 = '$escapedBase64';
                    var bin = atob(b64);
                    var len = bin.length;
                    var bytes = new Uint8Array(len);
                    for (var i = 0; i < len; i++) bytes[i] = bin.charCodeAt(i);
                    var file = new File([bytes], 'profile_pic.jpg', { type: 'image/jpeg' });
                    var dt = new DataTransfer();
                    dt.items.add(file);
                    return dt;
                }

                // 0. If mbasic redirected back to profile after submitting, mark done
                if (${if (hasFile) "true" else "false"} && isMbasic && !isMbasicPpPage && lowerHref.indexOf('profile.php') !== -1) {
                    bridge.reportPpStage('upload_done', 'Profile Uploaded');
                    return;
                }

                // 1. After photo is selected, look for Save / Use / Done / Set as profile picture button
                if (${if (hasFile) "true" else "false"}) {
                    var bodyLower = bodyTextFull.toLowerCase();

                    if (${elapsedSinceSave} >= 1400 && /(add a cover photo|where do you live|current city|hometown|add.*bio|you're all set|view profile)/i.test(bodyLower)) {
                        bridge.reportPpStage('upload_done', 'Profile Uploaded');
                        return;
                    }

                    var saveRegex = /^(save|save changes|use|use photo|use this photo|set as profile picture|make profile picture|done|post|update|upload|confirm|apply|next|continue|সংরক্ষণ|সংরক্ষণ করুন|সেভ করুন|আপলোড)$/i;
                    var saveTarget = findClickableByRegex(saveRegex, 45, true);
                    if (saveTarget) {
                        var stTxt = ((saveTarget.innerText || saveTarget.value || saveTarget.getAttribute('aria-label') || '') + '').trim();
                        if (!/cancel|discard|close|back|saved|skip|get started/i.test(stTxt)) {
                            if (canAttemptPp('save_clicked', 1300)) {
                                tapPpElement('save_clicked', 'Saving profile picture...', saveTarget);
                            }
                            return;
                        }
                    }

                    var stillUploading = /uploading|saving|processing|please wait/.test(bodyLower);
                    var hasVisibleInput = false;
                    var fileInputsNow = document.querySelectorAll('input[type="file"]');
                    for (var fi = 0; fi < fileInputsNow.length; fi++) {
                        if (isVisible(fileInputsNow[fi])) { hasVisibleInput = true; break; }
                    }
                    if (!stillUploading && !hasVisibleInput) {
                        if (${elapsedSinceSave} >= 2200 || (${elapsedSinceSave} < 0 && ${elapsedSinceFile} >= 6500)) {
                            bridge.reportPpStage('upload_done', 'Profile Uploaded');
                            return;
                        }
                    }
                    return;
                }

                // 2. Inject image file directly whenever an image file input exists in DOM
                var fileInputs = document.querySelectorAll('input[type="file"]');
                for (var fIdx = 0; fIdx < fileInputs.length; fIdx++) {
                    var input = fileInputs[fIdx];
                    var acceptAttr = (input.getAttribute('accept') || '').toLowerCase();
                    if (acceptAttr && acceptAttr.indexOf('image') === -1 && acceptAttr !== '*/*' && acceptAttr.indexOf('jpg') === -1 && acceptAttr.indexOf('png') === -1) {
                        continue;
                    }
                    if (input.dataset.rcSlot !== '$slotKey') {
                        var dt = makeDataTransfer();
                        input.files = dt.files;
                        input.dataset.rcSlot = '$slotKey';
                        try {
                            input.dispatchEvent(new Event('input', { bubbles: true }));
                            input.dispatchEvent(new Event('change', { bubbles: true }));
                        } catch (e) {}
                        bridge.reportPpStage('file_injected', 'Photo attached — saving...');
                        var form = input.form || input.closest('form');
                        if (form && isMbasic) {
                            var sub = form.querySelector('input[type="submit"], button[type="submit"]');
                            if (sub && isVisible(sub)) {
                                tapPpElement('save_clicked', 'Submitting photo...', sub);
                            } else {
                                setTimeout(function() { try { form.submit(); } catch (e) {} }, 250);
                                bridge.reportPpStage('save_clicked', 'Submitting photo...');
                            }
                        }
                        return;
                    }
                }

                // 3. Look for Profile Picture sheet/menu/wizard upload option (NEVER cover/story/avatar)
                var menuRegex = /(select profile picture|choose profile picture|choose new profile picture|upload.*photo|upload.*picture|upload a photo|add profile picture|add a profile picture|add picture|add photo|choose from library|choose from gallery|choose photo|select photo|take or select photo|change profile picture|new profile picture|প্রোফাইল ছবি|ছবি আপলোড)/i;
                var menuReject = /(view profile|see profile|guard|create avatar|add frame|cover|story|skip)/i;
                var rootsForMenu = (activeRoot && activeRoot !== document) ? [activeRoot, document] : [document];
                var bestMenuEl = null;
                var bestMenuArea = 999999999;

                for (var rm = 0; rm < rootsForMenu.length && !bestMenuEl; rm++) {
                    var menuEls = getInteractiveElements(rootsForMenu[rm]);
                    for (var m = 0; m < menuEls.length; m++) {
                        var mel = menuEls[m];
                        if (!isVisible(mel)) continue;
                        if (mel.closest && mel.closest('header, nav')) continue;
                        var mText = getElLabel(mel).trim();
                        if (!mText || mText.length > 75) continue;
                        if (menuReject.test(mText)) continue;
                        if (menuRegex.test(mText)) {
                            var mr = mel.getBoundingClientRect();
                            var area = mr.width * mr.height;
                            if (area < bestMenuArea && area > 300) {
                                bestMenuArea = area;
                                bestMenuEl = mel;
                            }
                        }
                    }
                    if (!bestMenuEl) {
                        var menuDivs = rootsForMenu[rm].querySelectorAll('div, span');
                        for (var md = 0; md < menuDivs.length; md++) {
                            var mdEl = menuDivs[md];
                            if (!isVisible(mdEl)) continue;
                            if (mdEl.closest && mdEl.closest('header, nav')) continue;
                            if (mdEl.children && mdEl.children.length > 3) continue;
                            var mdTxt = getElLabel(mdEl).trim();
                            if (!mdTxt || mdTxt.length > 70) continue;
                            if (menuReject.test(mdTxt)) continue;
                            if (menuRegex.test(mdTxt)) {
                                var mdr = mdEl.getBoundingClientRect();
                                var mda = mdr.width * mdr.height;
                                if (mdr.height >= 26 && mdr.width >= 60 && mda < bestMenuArea) {
                                    bestMenuArea = mda;
                                    bestMenuEl = mdEl;
                                }
                            }
                        }
                    }
                }
                if (bestMenuEl) {
                    if (canAttemptPp('menu_option_clicked', 1200)) {
                        tapPpElement('menu_option_clicked', 'Selecting upload photo option...', bestMenuEl);
                    }
                    return;
                }

                // 3.2 Edit Profile page OR "Add a profile picture" card: pick the Edit/Add/Upload button NEAREST vertically to "Profile picture" heading!
                var bodyTxt = bodyTextFull;
                var allEls = getInteractiveElements(activeRoot);
                if (/profile picture|profile photo/i.test(bodyTxt)) {
                    var headings = activeRoot.querySelectorAll('h1, h2, h3, [role="heading"], span, div');
                    var ppHeadingRect = null;
                    for (var h = 0; h < headings.length; h++) {
                        var hel = headings[h];
                        if (!isVisible(hel)) continue;
                        var ht = (hel.innerText || '').trim();
                        if (/^(profile picture|add a profile picture|profile photo|choose a profile picture)$/i.test(ht)) {
                            ppHeadingRect = hel.getBoundingClientRect();
                            break;
                        }
                    }
                    if (ppHeadingRect) {
                        var nearestBtn = null;
                        var nearestDist = 180;
                        var searchPools = [allEls, activeRoot.querySelectorAll('div, span')];
                        for (var sp = 0; sp < searchPools.length && !nearestBtn; sp++) {
                            var pool = searchPools[sp];
                            for (var b = 0; b < pool.length; b++) {
                                var bel = pool[b];
                                if (!isVisible(bel)) continue;
                                if (bel.closest && bel.closest('header, nav')) continue;
                                if (sp === 1 && bel.children && bel.children.length > 2) continue;
                                var bt = ((bel.innerText || bel.getAttribute('aria-label') || '') + '').trim();
                                if (/^(add|edit|change|upload|select|choose photo)$/i.test(bt)) {
                                    var br = bel.getBoundingClientRect();
                                    var dy = Math.abs(br.top - ppHeadingRect.top);
                                    if (dy < nearestDist) {
                                        nearestDist = dy;
                                        nearestBtn = bel;
                                    }
                                }
                            }
                        }
                        if (nearestBtn) {
                            if (canAttemptPp('menu_option_clicked', 1200)) {
                                tapPpElement('menu_option_clicked', 'Opening Profile Picture editor...', nearestBtn);
                            }
                            return;
                        }
                    }
                }

                // 3.5 If on profile.php and scrolled down away from the avatar header, jump cleanly back to top!
                var isOnMainProfileUrl = lowerHref.indexOf('profile.php') !== -1 && lowerHref.indexOf('/edit') === -1;
                if (isOnMainProfileUrl && activeRoot === document && (window.scrollY || window.pageYOffset || 0) > 60) {
                    try { window.scrollTo(0, 0); } catch (e) {}
                }

                // 4. Find Edit profile button + Profile Picture trigger on main profile page BEFORE checking wizard Skip buttons
                var hasEditProfileBtn = false;
                var editProfileBtn = null;
                for (var e = 0; e < allEls.length; e++) {
                    var eel = allEls[e];
                    if (!isVisible(eel)) continue;
                    var et = ((eel.innerText || eel.getAttribute('aria-label') || '') + '').trim();
                    if (/^edit profile$/i.test(et)) {
                        hasEditProfileBtn = true;
                        editProfileBtn = eel;
                        break;
                    }
                }
                if (!editProfileBtn) {
                    editProfileBtn = findClickableByRegex(/^edit profile$/i, 30, true);
                    if (editProfileBtn) hasEditProfileBtn = true;
                }

                var profileTrigger = null;
                var ppLabelRegex = /(profile\s*pic|profile\s*photo|change\s*profile|add\s*profile|edit\s*profile\s*pic|your\s*profile|প্রোফাইল)/i;
                var ppLabelReject = /(cover|story|edit profile|guard|menu|search|back|setup|setting up|^view profile picture$|^see profile picture$)/i;
                for (var p = 0; p < allEls.length; p++) {
                    var pel = allEls[p];
                    if (!isVisible(pel)) continue;
                    var plabel = getElLabel(pel).trim();
                    if (!plabel || plabel.length > 65) continue;
                    if (ppLabelReject.test(plabel)) continue;
                    if (ppLabelRegex.test(plabel)) {
                        var pr = pel.getBoundingClientRect();
                        var pcx = pr.left + pr.width * 0.5;
                        if (pr.top >= 40 && pr.bottom <= vh * 0.80 && pcx >= vw * 0.16 && pcx <= vw * 0.84) {
                            profileTrigger = pel;
                            break;
                        }
                    }
                }

                if (!profileTrigger && (hasEditProfileBtn || isOnMainProfileUrl)) {
                    var headerBottomY = editProfileBtn ? editProfileBtn.getBoundingClientRect().top : (vh * 0.78);
                    var cameraBadge = null;
                    var avatarCircle = null;
                    var scanList = document.querySelectorAll('[role="button"], button, a, [tabindex="0"], [aria-label]');
                    for (var s = 0; s < scanList.length; s++) {
                        var sel = scanList[s];
                        if (!isVisible(sel)) continue;
                        var sr = sel.getBoundingClientRect();
                        if (sr.top < 46 || sr.bottom > headerBottomY + 14) continue;
                        var scx = sr.left + sr.width * 0.5;
                        var slabel = getElLabel(sel);
                        if (/cover/i.test(slabel)) continue;

                        if (sr.width >= 22 && sr.width <= 72 && sr.height >= 22 && sr.height <= 72 &&
                            Math.abs(sr.width - sr.height) <= 20 && scx >= vw * 0.42 && scx <= vw * 0.78) {
                            if (sel.querySelector('svg, img, i') || (sel.getAttribute && sel.getAttribute('aria-label'))) {
                                cameraBadge = sel;
                            }
                        }

                        if (sr.width >= 80 && sr.width <= 240 && sr.height >= 80 && sr.height <= 240 &&
                            Math.abs(sr.width - sr.height) <= 30 && scx >= vw * 0.30 && scx <= vw * 0.70) {
                            avatarCircle = sel;
                        }
                    }

                    if (${attempts} === 0 && cameraBadge) {
                        profileTrigger = cameraBadge;
                    } else if (${attempts} === 1 && avatarCircle) {
                        profileTrigger = avatarCircle;
                    } else if (${attempts} >= 2 && editProfileBtn) {
                        profileTrigger = editProfileBtn;
                    } else {
                        profileTrigger = cameraBadge || avatarCircle || editProfileBtn;
                    }
                }

                // If 3 attempts on profile.php didn't open menu/input yet (or >16s stuck), go directly to Edit Profile!
                if (${attempts} >= 3 && !${if (editTried) "true" else "false"} && lowerHref.indexOf('/edit') === -1) {
                    if (editProfileBtn) {
                        if (canAttemptPp('profile_trigger_clicked', 1400)) {
                            tapPpElement('profile_trigger_clicked', 'Opening Edit Profile...', editProfileBtn);
                        }
                    } else {
                        bridge.reportPpStage('fallback_profile_edit', 'Opening Edit Profile...');
                    }
                    return;
                }

                if (profileTrigger && (hasEditProfileBtn || isOnMainProfileUrl)) {
                    if (canAttemptPp('profile_trigger_clicked', 1300)) {
                        tapPpElement('profile_trigger_clicked', 'Opening profile picture options...', profileTrigger);
                    }
                    return;
                }

                // 5. Full-screen Setup Wizard fallback (ONLY when NOT on main profile.php, strictly capped at 2 skips -> then Edit Profile!)
                var headSnippet = bodyTxt.slice(0, 320).toLowerCase();
                var isWizardScreen = (!hasEditProfileBtn || activeRoot !== document || lowerHref.indexOf('wizard') !== -1 || lowerHref.indexOf('nux') !== -1) &&
                    /keep setting up your profile|set up your profile|add a cover photo|where do you live|current city|hometown|workplace|add.*bio/i.test(bodyTxt);

                if (isWizardScreen || ${elapsedSinceStart} >= 16000) {
                    if (${wizardSkips} >= 2 || ${elapsedSinceStart} >= 16000) {
                        if (!${if (editTried) "true" else "false"}) {
                            bridge.reportPpStage('fallback_profile_edit', 'Opening Edit Profile...');
                        } else if (!${if (fallbackTried) "true" else "false"}) {
                            bridge.reportPpStage('fallback_profile_pp', 'Opening direct PP uploader...');
                        }
                        return;
                    }

                    var startWizBtn = findClickableByRegex(/^(get started|continue)$/i, 30, true);
                    if (startWizBtn) {
                        if (canAttemptPp('wizard_step_clicked', 1200)) {
                            tapPpElement('wizard_step_clicked', 'Opening profile setup...', startWizBtn);
                        }
                        return;
                    }

                    var isPpWizardStep = /profile picture|profile photo/i.test(headSnippet) && !/cover photo/i.test(headSnippet);
                    if (!isPpWizardStep) {
                        var skipBtn = findClickableByRegex(/^(skip|skip step|not now|maybe later)$/i, 30, true);
                        if (skipBtn) {
                            if (canAttemptPp('wizard_step_clicked', 1200)) {
                                tapPpElement('wizard_step_clicked', 'Skipping to Profile Picture...', skipBtn);
                            }
                            return;
                        }
                    }

                    if (!${if (editTried) "true" else "false"}) {
                        bridge.reportPpStage('fallback_profile_edit', 'Opening Edit Profile...');
                        return;
                    }
                }

                // 6. If on another page (e.g. photo viewer modal with no Upload option), try clicking Back / Close or Edit Profile
                var backBtn = findClickableByRegex(/^(close|back)$/i, 20, false);
                if (activeRoot !== document && backBtn && canAttemptPp('profile_trigger_clicked', 1500)) {
                    tapPpElement('profile_trigger_clicked', 'Returning to profile...', backBtn);
                    return;
                }
            } catch (e) {}
        })();
    """.trimIndent()
}

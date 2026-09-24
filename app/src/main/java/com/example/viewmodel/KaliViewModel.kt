package com.example.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CtfData
import com.example.data.KaliToolsData
import com.example.data.NetHunterData
import com.example.data.PayloadsData
import com.example.model.AppLanguage
import com.example.model.CtfChallenge
import com.example.model.KaliTool
import com.example.model.NetInterfaceInfo
import com.example.model.PortScanResult
import com.example.model.ReverseShellPayload
import com.example.model.ToolCategory
import com.example.terminal.KaliTerminalEngine
import com.example.util.CryptoUtils
import com.example.util.NetworkUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class MainTab(val titleEn: String, val titleFa: String) {
    TERMINAL("Terminal", "ترمینال"),
    ARSENAL("Arsenal", "ابزارها"),
    NETOPS("NetOps", "پویش شبکه"),
    CRYPTO("Crypto & Shells", "رمزنگاری و شل"),
    NETHUNTER("NetHunter & CTF", "نت‌هانتر و چالش")
}

class KaliViewModel(application: Application) : AndroidViewModel(application) {

    val terminalEngine = KaliTerminalEngine()

    private val _language = MutableStateFlow(AppLanguage.FA) // Default Persian per user request
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _currentTab = MutableStateFlow(MainTab.TERMINAL)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    // --- Arsenal Tab State ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<ToolCategory?>(null)
    val selectedCategory: StateFlow<ToolCategory?> = _selectedCategory.asStateFlow()

    private val _selectedTool = MutableStateFlow<KaliTool?>(null)
    val selectedTool: StateFlow<KaliTool?> = _selectedTool.asStateFlow()

    // --- NetOps State ---
    private val _scanTarget = MutableStateFlow("127.0.0.1")
    val scanTarget: StateFlow<String> = _scanTarget.asStateFlow()

    private val _scanPortsInput = MutableStateFlow("21, 22, 80, 443, 3306, 8080")
    val scanPortsInput: StateFlow<String> = _scanPortsInput.asStateFlow()

    private val _isScanningPorts = MutableStateFlow(false)
    val isScanningPorts: StateFlow<Boolean> = _isScanningPorts.asStateFlow()

    private val _scanProgress = MutableStateFlow(0f)
    val scanProgress: StateFlow<Float> = _scanProgress.asStateFlow()

    private val _scanResults = MutableStateFlow<List<PortScanResult>>(emptyList())
    val scanResults: StateFlow<List<PortScanResult>> = _scanResults.asStateFlow()

    private val _networkInterfaces = MutableStateFlow<List<NetInterfaceInfo>>(emptyList())
    val networkInterfaces: StateFlow<List<NetInterfaceInfo>> = _networkInterfaces.asStateFlow()

    // --- Ping Monitor State ---
    private val _pingHostInput = MutableStateFlow("8.8.8.8")
    val pingHostInput: StateFlow<String> = _pingHostInput.asStateFlow()

    private val _isPinging = MutableStateFlow(false)
    val isPinging: StateFlow<Boolean> = _isPinging.asStateFlow()

    private val _pingResultText = MutableStateFlow("")
    val pingResultText: StateFlow<String> = _pingResultText.asStateFlow()

    // --- Crypto & Shells State ---
    private val _cryptoInputText = MutableStateFlow("KaliLinuxMobile2026")
    val cryptoInputText: StateFlow<String> = _cryptoInputText.asStateFlow()

    private val _shellLhost = MutableStateFlow("192.168.1.100")
    val shellLhost: StateFlow<String> = _shellLhost.asStateFlow()

    private val _shellLport = MutableStateFlow("4444")
    val shellLport: StateFlow<String> = _shellLport.asStateFlow()

    // --- CTF & Lab State ---
    private val _ctfChallenges = MutableStateFlow(CtfData.challenges)
    val ctfChallenges: StateFlow<List<CtfChallenge>> = _ctfChallenges.asStateFlow()

    private val _ctfScore = MutableStateFlow(0)
    val ctfScore: StateFlow<Int> = _ctfScore.asStateFlow()

    init {
        refreshNetworkInterfaces()
    }

    fun toggleLanguage() {
        _language.value = if (_language.value == AppLanguage.FA) AppLanguage.EN else AppLanguage.FA
    }

    fun setTab(tab: MainTab) {
        _currentTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: ToolCategory?) {
        _selectedCategory.value = category
    }

    fun selectTool(tool: KaliTool?) {
        _selectedTool.value = tool
    }

    fun setScanTarget(target: String) {
        _scanTarget.value = target
    }

    fun setScanPorts(ports: String) {
        _scanPortsInput.value = ports
    }

    fun setPingHost(host: String) {
        _pingHostInput.value = host
    }

    fun setCryptoInput(text: String) {
        _cryptoInputText.value = text
    }

    fun setShellParams(lhost: String, lport: String) {
        _shellLhost.value = lhost
        _shellLport.value = lport
    }

    fun refreshNetworkInterfaces() {
        viewModelScope.launch {
            _networkInterfaces.value = NetworkUtils.getNetworkInterfaces()
        }
    }

    fun startPortScan() {
        if (_isScanningPorts.value) return
        val target = _scanTarget.value.trim().removePrefix("http://").removePrefix("https://")
        if (target.isEmpty()) return

        val ports = _scanPortsInput.value.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..65535 }

        if (ports.isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            _isScanningPorts.value = true
            _scanResults.value = emptyList()
            val results = mutableListOf<PortScanResult>()

            ports.forEachIndexed { index, port ->
                _scanProgress.value = (index + 1).toFloat() / ports.size
                val res = NetworkUtils.scanSinglePort(target, port, 300)
                results.add(res)
                _scanResults.value = results.toList()
            }
            _isScanningPorts.value = false
            _scanProgress.value = 1f
        }
    }

    fun startPingTest() {
        if (_isPinging.value) return
        val host = _pingHostInput.value.trim()
        if (host.isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            _isPinging.value = true
            _pingResultText.value = "Pinging $host ..."
            val (ok, rtt) = NetworkUtils.pingHost(host, 2000)
            if (ok) {
                _pingResultText.value = "Host $host is ALIVE! Round-trip time: ${rtt}ms"
            } else {
                _pingResultText.value = "Host $host unreachable or timeout (${rtt}ms)."
            }
            _isPinging.value = false
        }
    }

    fun executeInTerminal(cmd: String) {
        _currentTab.value = MainTab.TERMINAL
        viewModelScope.launch {
            terminalEngine.executeCommand(cmd)
        }
    }

    fun submitCtfAnswer(challengeId: String, userAnswer: String): Boolean {
        val list = _ctfChallenges.value.toMutableList()
        val index = list.indexOfFirst { it.id == challengeId }
        if (index != -1) {
            val challenge = list[index]
            if (challenge.answer.trim().equals(userAnswer.trim(), ignoreCase = true)) {
                if (!challenge.isSolved) {
                    list[index] = challenge.copy(isSolved = true)
                    _ctfChallenges.value = list
                    _ctfScore.value += challenge.points
                }
                return true
            }
        }
        return false
    }

    fun copyToClipboard(text: String, label: String = "Kali Linux") {
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(getApplication(), "Copied to clipboard: $text", Toast.LENGTH_SHORT).show()
    }
}

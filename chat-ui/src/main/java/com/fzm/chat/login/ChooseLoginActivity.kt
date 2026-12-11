package com.fzm.chat.login

import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.fzm.chat.R
import com.fzm.chat.W
import com.fzm.chat.biz.base.BizActivity
import com.fzm.chat.core.data.ChatConfig
import com.fzm.chat.core.logic.ServerManager
import com.fzm.chat.core.session.data.UserPreference
import com.fzm.chat.databinding.ActivityChooseLoginBinding
import com.fzm.chat.login.words.ImportAccountViewModel
import com.fzm.chat.router.app.AppModule
import com.fzm.chat.router.biz.BizModule
import com.fzm.chat.router.main.MainModule
import com.fzm.chat.vm.ChooseServerViewModel
import com.zjy.architecture.ext.toast
import com.zjy.architecture.util.ActivityUtils
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * @author zhengjy
 * @since 2020/12/09
 * Description:
 */
@Route(path = MainModule.CHOOSE_LOGIN)
class ChooseLoginActivity : BizActivity(), View.OnClickListener {

    @JvmField
    @Autowired
    var expired: Boolean = false


    private val viewModel by viewModel<ChooseServerViewModel>()
    private val importViewModel by viewModel<ImportAccountViewModel>()
    private val binding by init { ActivityChooseLoginBinding.inflate(layoutInflater) }
    val preference: UserPreference
        get() = UserPreference.getInstance()
    override val root: View
        get() = binding.root

    override fun initView() {
        ARouter.getInstance().inject(this)
        setAgreementText()
        // 上架版必须展示并勾选用户协议/隐私政策；其他版本在配置了协议地址时也展示
        if (W.PHONE_LOGIN_ONLY || ChatConfig.TERMS_URL.isNotEmpty()) {
            binding.llUserProtocol.visibility = View.VISIBLE
        }
        viewModel.serverFetchFail.observe(this) { toast(it) }
        if (expired) {
            toast("登录失效，请重新登录")
        }
        if (W.PHONE_LOGIN_ONLY) {
            // 手机号登录版本：首页不展示创建/导入恢复码，也不展示本地钱包账号管理
            binding.llMnemonic.visibility = View.GONE
            binding.tvAccountManager.visibility = View.GONE
            binding.tvLoginHint.text = getString(R.string.login_use_phone)
        }
    }

    override fun initData() {
        importViewModel.importResult.observe(this) {
            if (it != null) {
                applicationContext?.toast(R.string.chat_login_mnem_import_success)
                ARouter.getInstance().build(AppModule.MAIN).navigation()
                binding.root.postDelayed({ finish() }, 500)
            } else {
                toast(R.string.chat_login_mnem_import_fail)
            }
        }
        viewModel.fetchServerList(false)

//        binding.btnLogin.setOnClickListener {
//            Toast.makeText(this@ChooseLoginActivity, "登录中...", Toast.LENGTH_SHORT).show()
//            val mnem = preference.getMnemonicStringWithDefaultPwd() ?: ""
//            if (mnem.isEmpty()) {
//                val dialog by route<PasswordVerifyFragment>(
//                    MainModule.VERIFY_ENC_PWD,
//                    bundleOf("type" to 0)
//                )
//                dialog?.setOnPasswordVerifyListener(object :
//                    PasswordVerifier.OnPasswordVerifyListener {
//                    override fun onSuccess(password: String) {
//                        lifecycleScope.launch(Dispatchers.IO) {
//                            val mnem = MnemonicManager.getMnemonicWords(password)
//                            gotoMain(mnem)
//                        }
//
//                    }
//                })
//                dialog?.show(supportFragmentManager, "VERIFY_ENC_PWD")
//            } else {
//                gotoMain(mnem)
//            }
//
//        }
    }

    private fun gotoMain(mnem: String) {
        //importViewModel.importMnemonic(mnem)
    }

    override fun setEvent() {
        binding.chooseServer.setOnClickListener(this)
        binding.tvCreate.setOnClickListener(this)
        binding.tvImport.setOnClickListener(this)
        binding.llLogin.setOnClickListener(this)
        binding.tvAccountManager.setOnClickListener(this)
    }

    private fun setAgreementText() {
        val text = getString(R.string.chat_login_tips_agreement)
        val ssb = SpannableStringBuilder(text)
        val accent = resources.getColor(R.color.biz_color_accent)
        bindAgreementLink(ssb, text, "《用户服务协议》", ChatConfig.TERMS_URL, accent)
        bindAgreementLink(ssb, text, "《隐私政策》", ChatConfig.PRIVACY_URL, accent)
        binding.tvProtocol.text = ssb
        binding.tvProtocol.movementMethod = LinkMovementMethod.getInstance()
        binding.tvProtocol.highlightColor = android.graphics.Color.TRANSPARENT
    }

    private fun bindAgreementLink(
        ssb: SpannableStringBuilder,
        text: String,
        label: String,
        url: String,
        color: Int
    ) {
        val start = text.indexOf(label)
        if (start < 0) return
        val end = start + label.length
        val span: ClickableSpan = object : ClickableSpan() {
            override fun onClick(widget: View) {
                if (url.isEmpty()) return
                ARouter.getInstance().build(BizModule.WEB_ACTIVITY)
                    .withString("url", url)
                    .withBoolean("showTitle", true)
                    .navigation()
            }

            override fun updateDrawState(ds: TextPaint) {
                ds.color = color
                ds.isUnderlineText = false
            }
        }
        ssb.setSpan(span, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        ssb.setSpan(ForegroundColorSpan(color), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
    }

    private fun checkPrepared(action: () -> Unit) {
        if (binding.llUserProtocol.visibility == View.VISIBLE && !binding.cbAgree.isChecked) {
            toast(R.string.chat_login_tips_agree_protocol)
            return
        }
        if (!ServerManager.isOnline()) {
            toast(R.string.chat_login_tips_choose_server)
            return
        }
        action.invoke()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.choose_server -> {
                ARouter.getInstance().build(MainModule.CHOOSE_SERVER).navigation()
            }

            R.id.tv_create -> {
                checkPrepared {
                    ARouter.getInstance().build(MainModule.CREATE_WALLET).navigation()
                }
            }

            R.id.tv_import -> {
                checkPrepared {
                    ARouter.getInstance().build(MainModule.IMPORT_ACCOUNT).navigation()
                }
            }

            R.id.ll_login -> {
                checkPrepared {
                    ARouter.getInstance().build(MainModule.LOGIN).navigation()
                }
            }
            R.id.tv_account_manager->{
                checkPrepared {
                    ARouter.getInstance().build(MainModule.ACCOUNT_MANAGER).navigation()
                }
            }

        }
    }

    private var lastExitTime = 0L

    override fun onBackPressedSupport() {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastExitTime > 1500L) {
            toast(R.string.chat_click_again_to_exit)
            lastExitTime = currentTime
        } else {
            ActivityUtils.exitApp()
        }
    }
}
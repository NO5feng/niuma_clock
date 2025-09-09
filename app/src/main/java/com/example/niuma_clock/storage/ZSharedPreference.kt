package com.example.niuma_clock.storage

import com.tencent.mmkv.MMKV


open class ZSharedPreference(protected val module: String) {
    private val mmkv: MMKV by lazy { MMKV.mmkvWithID(module, MMKV.MULTI_PROCESS_MODE) }

    protected open fun getIntValue(key: String?, defValue: Int): Int {
        return mmkv.decodeInt(key, defValue)
    }

    protected open fun setIntValue(key: String?, value: Int) {
        mmkv.encode(key, value)
    }

    protected open fun getFloatValue(key: String?, defValue: Float): Float {
        return mmkv.decodeFloat(key, defValue)
    }

    protected open fun setFloatValue(key: String?, value: Float) {
        mmkv.encode(key, value)
    }

    protected open fun getStringValue(key: String?, defValue: String?): String? {
        return mmkv.decodeString(key, defValue)
    }

    protected open fun setStringValue(key: String?, value: String?) {
        mmkv.encode(key, value)
    }

    protected open fun getLongValue(key: String?, defValue: Long): Long {
        return mmkv.decodeLong(key, defValue)
    }

    protected open fun getBooleanValue(key: String?, defValue: Boolean): Boolean {
        return mmkv.decodeBool(key, defValue)
    }

    protected open fun setBooleanValue(key: String?, value: Boolean) {
        mmkv.encode(key, value)
    }

    protected open fun setLongValue(key: String?, value: Long) {
        mmkv.encode(key, value)
    }

}
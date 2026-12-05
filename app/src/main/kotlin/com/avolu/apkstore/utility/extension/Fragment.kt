package com.avolu.apkstore.utility.extension

import androidx.fragment.app.Fragment
import com.avolu.apkstore.MainActivity

inline val Fragment.mainActivity: MainActivity
    get() = requireActivity() as MainActivity

package dev.kitty.app.ui.animation.predictiveback

import dev.kitty.app.ui.utils.theme.PageTransitionAnimation
import top.yukonga.miuix.kmp.nav.transition.NavTransition

fun kittyNavTransition(animation: PageTransitionAnimation): NavTransition =
    when (animation) {
        PageTransitionAnimation.AOSP -> {
            AospNavTransition
        }

        PageTransitionAnimation.MIUIX -> {
            top.yukonga.miuix.kmp.nav.transition.NavTransitions.MiuixDefault
        }
    }

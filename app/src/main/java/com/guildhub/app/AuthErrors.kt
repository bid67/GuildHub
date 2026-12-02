package com.guildhub.app

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

/** Turns long Firebase errors into short, friendly messages. */
object AuthErrors {
    fun message(e: Exception?): String = when (e) {
        is FirebaseNetworkException -> "No internet connection. Please try again."
        is FirebaseTooManyRequestsException -> "Too many attempts. Please wait a moment."
        is FirebaseAuthWeakPasswordException -> "Password is too weak. Use at least 6 characters."
        is FirebaseAuthUserCollisionException -> "That email is already registered. Try logging in."
        is FirebaseAuthInvalidUserException ->
            if (e.errorCode == "ERROR_USER_DISABLED") "This account has been disabled." else "Wrong email or password"
        is FirebaseAuthInvalidCredentialsException ->
            if (e.errorCode == "ERROR_INVALID_EMAIL") "That email address looks invalid." else "Wrong email or password"
        is FirebaseAuthException -> "Could not sign in. Please try again."
        else -> "Something went wrong. Please try again."
    }
}

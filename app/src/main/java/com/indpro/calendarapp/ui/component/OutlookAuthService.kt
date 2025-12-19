package com.indpro.calendarapp.data.remote.outlook

import android.app.Activity
import android.content.Context
import com.indpro.calendarapp.R
import com.microsoft.identity.client.AcquireTokenParameters
import com.microsoft.identity.client.AcquireTokenSilentParameters
import com.microsoft.identity.client.AuthenticationCallback
import com.microsoft.identity.client.IAuthenticationResult
import com.microsoft.identity.client.IAccount
import com.microsoft.identity.client.IMultipleAccountPublicClientApplication
import com.microsoft.identity.client.IPublicClientApplication
import com.microsoft.identity.client.PublicClientApplication
import com.microsoft.identity.client.exception.MsalException
import com.microsoft.identity.client.SilentAuthenticationCallback
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class OutlookAuthService @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private var msalClient: IMultipleAccountPublicClientApplication? = null
    private val scopes = arrayOf("Calendars.Read")

    init {
        PublicClientApplication.createMultipleAccountPublicClientApplication(
            context,
            R.raw.auth_config_multiple_account,
            object : IPublicClientApplication.IMultipleAccountApplicationCreatedListener {
                override fun onCreated(application: IMultipleAccountPublicClientApplication) {
                    msalClient = application
                }

                override fun onError(exception: MsalException) {
                    // Handle error
                }
            }
        )
    }

    suspend fun acquireToken(activity: Activity): IAuthenticationResult =
        suspendCancellableCoroutine { continuation ->
            val parameters = AcquireTokenParameters.Builder()
                .startAuthorizationFromActivity(activity)
                .withScopes(scopes.toMutableList())
                .withCallback(object : AuthenticationCallback {
                    override fun onSuccess(authenticationResult: IAuthenticationResult) {
                        continuation.resume(authenticationResult)
                    }

                    override fun onError(exception: MsalException) {
                        continuation.resumeWithException(exception)
                    }

                    override fun onCancel() {
                        continuation.cancel()
                    }
                })
                .build()
            msalClient?.acquireToken(parameters)
        }

    suspend fun acquireTokenSilent(account: IAccount): IAuthenticationResult =
        suspendCancellableCoroutine { continuation ->
            val authority = msalClient?.configuration?.defaultAuthority?.authorityURL?.toString() ?: ""
            val parameters = AcquireTokenSilentParameters.Builder()
                .forAccount(account)
                .fromAuthority(authority)
                .withScopes(scopes.toMutableList())
                .withCallback(object : SilentAuthenticationCallback {
                    override fun onSuccess(authenticationResult: IAuthenticationResult) {
                        continuation.resume(authenticationResult)
                    }
                    override fun onError(exception: MsalException) {
                        continuation.resumeWithException(exception)
                    }
                }).build()
            msalClient?.acquireTokenSilentAsync(parameters)
        }

    suspend fun getAccounts(): List<IAccount> = suspendCancellableCoroutine { continuation ->
        msalClient?.getAccounts(object : IPublicClientApplication.LoadAccountsCallback {
            override fun onTaskCompleted(result: MutableList<IAccount>?) {
                continuation.resume(result ?: emptyList())
            }

            override fun onError(exception: MsalException) {
                continuation.resumeWithException(exception)
            }
        })
    }

    suspend fun signOut(account: IAccount): Boolean = suspendCancellableCoroutine { continuation ->
        msalClient?.removeAccount(account, object: IMultipleAccountPublicClientApplication.RemoveAccountCallback {
            override fun onRemoved() {
                continuation.resume(true)
            }

            override fun onError(exception: MsalException) {
                continuation.resumeWithException(exception)
            }
        })
    }
}

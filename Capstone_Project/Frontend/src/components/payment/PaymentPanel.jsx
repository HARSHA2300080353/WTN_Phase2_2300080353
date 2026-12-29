import { useEffect, useRef, useState } from 'react'

import {
  CreditCard,
  ShieldCheck,
  Lock,
  CheckCircle2,
  AlertCircle,
  LoaderCircle,
  RefreshCw
} from 'lucide-react'

import { useAuth } from '../../context/AuthContext'
import { paymentApi } from '../../api/paymentApi'
import { getErrorMessage } from '../../api/client'
import { loadRazorpay } from '../../utils/razorpay'
import { formatPrice } from '../../utils/format'

import './PaymentPanel.css'

function readProof(key) {
  try {
    return JSON.parse(
      sessionStorage.getItem(key) || 'null'
    )
  } catch {
    return null
  }
}

export default function PaymentPanel({
  order,
  onPaymentVerified,
  onBusyChange
}) {
  const { user } = useAuth()

  const proofKey =
    `shopverse_payment_${user.userId}_${order.id}`

  const [proof, setProof] = useState(
    () => readProof(proofKey)
  )

  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [payment, setPayment] = useState(null)

  const operationLock = useRef(false)

  useEffect(() => {
  onBusyChange?.(
    busy || Boolean(proof)
  )
}, [busy, proof, onBusyChange])

useEffect(() => {
  return () => onBusyChange?.(false)
}, [onBusyChange])

  const synchronized = Boolean(
    payment?.status === 'SUCCESS' &&
    payment?.signatureVerified &&
    payment?.orderSynchronized &&
    payment?.inventoryConfirmed
  )

  function finishOperation() {
    operationLock.current = false
    setBusy(false)
  }

  function saveProof(details) {
    setProof(details)

    try {
      sessionStorage.setItem(
        proofKey,
        JSON.stringify(details)
      )
    } catch {
      // Keep verification details in memory.
    }
  }

  function clearProof() {
    setProof(null)

    try {
      sessionStorage.removeItem(proofKey)
    } catch {
      // No action required.
    }
  }

  async function getExistingPayment() {
    try {
      const response = await paymentApi.getPayment(
        order.id
      )

      return response.data

    } catch (requestError) {
      if (requestError.response?.status === 404) {
        return null
      }

      throw requestError
    }
  }

  function acceptPayment(data) {
    setPayment(data)

    if (
      data.status !== 'SUCCESS' ||
      !data.signatureVerified
    ) {
      setMessage(
        'Payment confirmation is still pending.'
      )

      return
    }

    clearProof()

    if (
      data.orderSynchronized &&
      data.inventoryConfirmed
    ) {
      setMessage(
        'Payment verified successfully.'
      )

      onPaymentVerified?.()

    } else {
      setMessage(
        'Payment received. Order confirmation is pending. Do not pay again.'
      )
    }
  }

  async function verifyPayment(details) {
    operationLock.current = true

    setBusy(true)
    setError('')
    setMessage('Verifying your payment...')

    saveProof(details)

    try {
      const response = await paymentApi.verifyPayment(
        details
      )

      acceptPayment(response.data)

    } catch (requestError) {
      setMessage('')

      setError(
        `${getErrorMessage(requestError)}. Do not pay again. Retry verification.`
      )

    } finally {
      finishOperation()
    }
  }

  async function retrySynchronization() {
    if (operationLock.current) return

    operationLock.current = true

    setBusy(true)
    setError('')
    setMessage('Confirming your order...')

    try {
      const response =
        await paymentApi.retrySynchronization(
          order.id
        )

      acceptPayment(response.data)

    } catch (requestError) {
      setMessage('')
      setError(getErrorMessage(requestError))

    } finally {
      finishOperation()
    }
  }

  async function checkPaymentStatus() {
    if (operationLock.current) return

    operationLock.current = true

    setBusy(true)
    setError('')

    try {
      const existingPayment =
        await getExistingPayment()

      if (!existingPayment) {
        setMessage(
          'No payment has been initiated yet.'
        )

        return
      }

      acceptPayment(existingPayment)

    } catch (requestError) {
      setError(getErrorMessage(requestError))

    } finally {
      finishOperation()
    }
  }

  async function handlePayment() {
    if (operationLock.current) return

    if (proof) {
      await verifyPayment(proof)
      return
    }

    operationLock.current = true

    setBusy(true)
    setError('')
    setMessage('Preparing secure checkout...')

    let opened = false

    try {
      const existingPayment =
        await getExistingPayment()

      if (existingPayment?.status === 'SUCCESS') {
        acceptPayment(existingPayment)
        return
      }

      if (
        order.paymentStatus !== 'PENDING' ||
        ![
          'PENDING_PAYMENT',
          'PAYMENT_IN_PROGRESS'
        ].includes(order.status)
      ) {
        throw new Error(
          'This order is not eligible for payment.'
        )
      }

      const sdkLoaded = await loadRazorpay()

      if (!sdkLoaded) {
        throw new Error(
          'Unable to load Razorpay. Check your internet connection.'
        )
      }

      const response =
        await paymentApi.createPayment(order.id)

      const checkout = response.data

      if (
        !checkout.razorpayKeyId?.startsWith('rzp_test_')
      ) {
        throw new Error(
          'Only Razorpay Test Mode payments are allowed.'
        )
      }

      if (
        Number(checkout.orderId) !== Number(order.id) ||
        checkout.currency !== 'INR' ||
        !checkout.razorpayOrderId ||
        !Number.isSafeInteger(checkout.amountInPaise) ||
        checkout.amountInPaise <= 0 ||
        checkout.amountInPaise !==
          Math.round(Number(order.totalAmount) * 100)
      ) {
        throw new Error(
          'Invalid payment details received from server.'
        )
      }

      let successReceived = false
      let failureReceived = false

      const options = {
        key: checkout.razorpayKeyId,

        amount: checkout.amountInPaise,

        currency: checkout.currency,

        name: 'ShopVerse',

        description: `Payment for order ${order.orderNumber}`,

        order_id: checkout.razorpayOrderId,

        prefill: {
          name: checkout.customerName || user.name,
          email: checkout.customerEmail || user.email
        },

        theme: {
          color: '#2563eb'
        },

        handler: async function (result) {
          successReceived = true

          await verifyPayment({
            orderId: Number(order.id),

            razorpayOrderId:
              result.razorpay_order_id,

            razorpayPaymentId:
              result.razorpay_payment_id,

            razorpaySignature:
              result.razorpay_signature
          })
        },

        modal: {
          confirm_close: true,

          ondismiss: function () {
            if (successReceived) return

            setMessage('')

            if (!failureReceived) {
              setMessage(
                'Payment window closed. Check payment status before retrying.'
              )
            }

            finishOperation()
          }
        }
      }

      const razorpay = new window.Razorpay(options)

      razorpay.on('payment.failed', function () {
        failureReceived = true

        setMessage('')

        setError(
          'Payment attempt failed. You can retry inside the Razorpay window.'
        )
      })

      setMessage('Complete your test payment.')

      razorpay.open()

      opened = true

    } catch (requestError) {
      setMessage('')
      setError(getErrorMessage(requestError))

    } finally {
      if (!opened) {
        finishOperation()
      }
    }
  }

  return (
    <section className="payment-panel">

      <div className="payment-panel-header">

        <div className="payment-panel-icon">
          <ShieldCheck size={28} />
        </div>

        <div>
          <h2>Secure payment</h2>
          <p>Powered by Razorpay</p>
        </div>

        <span className="payment-test-badge">
          TEST MODE
        </span>

      </div>

      <div className="payment-amount-box">
        <span>Amount payable</span>

        <strong>
          {formatPrice(order.totalAmount)}
        </strong>
      </div>

      {error && (
        <div
          className="payment-feedback payment-error"
          role="alert"
        >
          <AlertCircle size={20} />
          <span>{error}</span>
        </div>
      )}

      {message && (
        <div
          className="payment-feedback"
          role="status"
        >
          {synchronized
            ? <CheckCircle2 size={20} />
            : <AlertCircle size={20} />
          }

          <span>{message}</span>
        </div>
      )}

      {synchronized ? (

        <div className="payment-completed">
          <CheckCircle2 size={23} />
          Payment successful
        </div>

      ) : payment?.status === 'SUCCESS' ? (

        <button
          type="button"
          className="payment-submit-button"
          disabled={busy}
          onClick={retrySynchronization}
        >
          <RefreshCw size={19} />

          {busy
            ? 'Confirming order...'
            : 'Retry order confirmation'}
        </button>

      ) : (

        <button
          type="button"
          className="payment-submit-button"
          disabled={busy}
          onClick={handlePayment}
        >
          {busy
            ? <LoaderCircle
                className="payment-spinner"
                size={21}
              />
            : <CreditCard size={21} />
          }

          {busy
            ? 'Processing...'
            : proof
              ? 'Retry payment verification'
              : `Pay ${formatPrice(order.totalAmount)}`
          }
        </button>

      )}

      <button
        type="button"
        className="payment-check-button"
        onClick={checkPaymentStatus}
        disabled={busy}
      >
        <RefreshCw size={15} />
        Check payment status
      </button>

      <div className="payment-security-info">
        <Lock size={15} />

        <span>
          Simulated transaction. No real money charged.
        </span>
      </div>

    </section>
  )
}
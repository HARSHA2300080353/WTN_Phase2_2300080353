let checkoutPromise = null

export function loadRazorpay() {
  if (typeof window.Razorpay === 'function') {
    return Promise.resolve(true)
  }

  if (checkoutPromise) {
    return checkoutPromise
  }

  checkoutPromise = new Promise((resolve) => {
    const script = document.createElement('script')

    script.src = 'https://checkout.razorpay.com/v1/checkout.js'
    script.async = true

    const timer = window.setTimeout(() => {
      script.remove()
      resolve(false)
    }, 15000)

    script.onload = () => {
      window.clearTimeout(timer)

      resolve(typeof window.Razorpay === 'function')
    }

    script.onerror = () => {
      window.clearTimeout(timer)
      script.remove()
      resolve(false)
    }

    document.head.appendChild(script)
  }).then(loaded => {
    if (!loaded) {
      checkoutPromise = null
    }

    return loaded
  })

  return checkoutPromise
}
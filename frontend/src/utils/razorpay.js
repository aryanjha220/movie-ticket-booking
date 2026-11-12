// Loads Razorpay's checkout script once, on demand
let pending = null

export function loadRazorpay() {
  if (window.Razorpay) return Promise.resolve()
  if (!pending) {
    pending = new Promise((resolve, reject) => {
      const script = document.createElement('script')
      script.src = 'https://checkout.razorpay.com/v1/checkout.js'
      script.onload = resolve
      script.onerror = () => {
        pending = null
        reject(new Error('Couldn’t load the payment window. Check your internet connection.'))
      }
      document.body.appendChild(script)
    })
  }
  return pending
}

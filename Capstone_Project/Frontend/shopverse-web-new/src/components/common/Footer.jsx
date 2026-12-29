import { Link } from 'react-router-dom'
import { ShoppingBag } from 'lucide-react'

export default function Footer() {
  return (
    <footer className="footer">

      <div className="footer-inner">

        <Link to="/" className="brand footer-brand">
          <ShoppingBag size={25} />
          ShopVerse
        </Link>

        <div className="footer-links">

          <Link to="/">Home</Link>

          <Link to="/?categoryId=1">
            Electronics
          </Link>

          <Link to="/?categoryId=2">
            Fashion
          </Link>

          <Link to="/?categoryId=3">
            Home Appliances
          </Link>

        </div>

      </div>

      <div className="footer-bottom">

        <div>
          &copy; {new Date().getFullYear()} ShopVerse
          {' | Developed by '}
          <strong>Amara Sri Harsha</strong>
        </div>

        <div style={{ marginTop: '6px', fontSize: '12px' }}>
          All rights reserved.
        </div>

      </div>

    </footer>
  )
}
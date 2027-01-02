import { useNavigate } from 'react-router'
import styles from './MobileBackButton.module.css'

/** React Router starts at index zero even when an external page preceded a deep link. */
export function useAppBack() {
  const navigate = useNavigate()
  return () => {
    if (window.history.state?.idx > 0) navigate(-1)
    else navigate('/', { replace: true })
  }
}

export function MobileBackButton({ onBack, menuItem = false }: { onBack: () => void; menuItem?: boolean }) {
  return (
    <button type="button" className={styles.back} role={menuItem ? 'menuitem' : undefined} onClick={onBack} aria-label="Back">
      <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
        strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" aria-hidden>
        <path d="M15 5l-7 7 7 7" />
      </svg>
      <span>Back</span>
    </button>
  )
}

import styles from './Prompt.module.css'

/** How far along a prompt's picks are ("1 of 2"), lit once there are enough to go on. */
export function PromptProgress({ children, ready }: { children: string; ready: boolean }) {
  return <span className={styles.progress} data-ready={ready || undefined} role="status">{children}</span>
}

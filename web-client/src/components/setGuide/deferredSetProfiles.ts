import { deferredModule } from '@/utils/deferredModule'

/** The Set guide's profiles for screens that only borrow a tagline and shouldn't wait for them all. */
export const deferredSetProfiles = deferredModule(() => import('./setProfiles'))

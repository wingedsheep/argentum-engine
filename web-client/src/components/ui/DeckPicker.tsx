/**
 * DeckPicker — tabbed deck selector for the quick-game and tournament lobby flows.
 *
 * Tabs:
 *   - My decks: the unified deck library (cloud + browser), as a full-art deck gallery
 *   - Examples: server-supplied starter decks, same gallery tiles — selected in place, like a
 *               saved deck; "Customize" copies one into Paste
 *   - Paste:    free-form deck list parser ("4 Lightning Bolt" / "Lightning Bolt x4")
 *   - Random:   defer to the server (empty deck list → random sealed pool)
 *
 * Emits the current deck list to the parent via `onDeckChange`. When the picker
 * is in "Random" mode it emits `{}`, which the existing server endpoints already
 * treat as "generate a random deck for me".
 *
 * The picker also surfaces server-side validation (≥ 60 cards, 4-of rule, unknown
 * card resolution) and quick stats (color distribution, mana curve, type counts).
 *
 * Data dependencies:
 *   GET  /api/cards            — slim metadata for every card (validation + stats)
 *   GET  /api/decks/examples   — the starter decks shown in the Examples tab
 *   POST /api/decks/validate   — authoritative validation pass when a list is non-empty
 */
import { type SupplementaryDecks, supplementaryDecks } from '@/types/supplementaryDecks'
import { useCallback, useEffect, useId, useMemo, useRef, useState } from 'react'
import type { PrintingRef } from '@/types'
import type { AvailableSet } from '@/types/messages'
import {
  type SavedDeck,
  commandersOf,
  pinnedPrintingsOf,
  mergeCommanderIntoCards,
  stripCommanderFromCards,
} from '@/store/deckLibrary'
import { type UnifiedDeck, useUnifiedDecks } from '@/store/useUnifiedDecks'
import { useSaveDeck } from '@/store/useSaveDeck'
import { useCardIndex } from '@/store/useCardIndex'
import {
  autoBuiltDeckSize,
  labelForFormat,
  type LegalityDecks,
  useDeckLegalFormats,
} from '@/utils/deckLegality'
import {
  DeckSummary,
  computeDeckStats,
  type DeckValidationResult,
} from './DeckSummary'
import {
  DeckTile,
  DeckTileActionButton,
  deckTileModel,
} from '@/components/deck/DeckTile'
import { formatDeckText, parseDeckText } from './deckPasteText'
import { type CommanderOverride, effectiveCommanders } from './pasteCommanders'
import { PasteCommanderPicker } from './PasteCommanderPicker'
import { catalogLookup } from '../deckbuilder/parseArenaDeck'
import type { CardSummary } from '../deckbuilder/cardFilter'
import { SetSelector, rollRandomSet } from './SetSelector'
import { HelpTip } from '@/components/help/HelpTip'
import styles from './DeckPicker.module.css'

export type DeckPickerTab = 'saved' | 'examples' | 'paste' | 'random'
type Tab = DeckPickerTab

export interface DeckPickerProps {
  /**
   * Emitted whenever the deck content changes. The deck list is the full deck (including the
   * commander, when applicable, merged into the card counts). The optional `commander` is the
   * designated commander card name when the active selection has one. Quick
   * Game / Premade-Decks tournament flows pass it through to the server so commander-shape
   * formats can wire the engine into Format.Commander. `secondCommander` is the partner of
   * `commander` for a partner pair (CR 702.124); both are stripped from `deckList` alike.
   */
  onDeckChange: (
    deckList: Record<string, number>,
    commander?: string | null,
    sideboard?: Record<string, number>,
    secondCommander?: string | null,
    /** The deck's companion (CR 702.139) — a card on `sideboard` — or null. */
    companion?: string | null,
    /**
     * The format the chosen deck was built for — a saved deck's or an example's — or null for a
     * pasted list or a random pool. A hint the server checks, never trusts: the AI on Auto builds
     * a deck for it.
     */
    deckFormat?: string | null,
    /** The printings the chosen deck pins, card name → printing, its commanders' included. */
    printings?: Readonly<Record<string, PrintingRef>>,
    supplements?: SupplementaryDecks,
  ) => void
  onValidityChange?: (isValid: boolean) => void
  /**
   * Whether the game runs Commander rules, so the deck needs a designated commander. This is the
   * lobby's Rules axis, which can be on with no {@link format} at all; left out, a commander-shape
   * format implies it.
   */
  commanderRules?: boolean | undefined
  /** Fired with whether a deck is chosen that {@link commanderRules} can't play for want of a commander. */
  onCommanderMissingChange?: (missing: boolean) => void
  /** Fired with whether a pasted list is what is being played: it has no name to report. */
  onPastedChange?: (pasted: boolean) => void
  /** Set selection for quick-game Random decks. Empty means the server chooses a set. */
  onSetCodesChange?: (setCodes: readonly string[]) => void
  /** Initial set code for the Random tab — used to re-hydrate after a reconnect. */
  initialSetCode?: string | null
  initialSetCodes?: readonly string[]
  /** Available sets for the Random tab set picker. Empty list hides the picker. */
  availableSets?: ReadonlyArray<AvailableSet>
  disabled?: boolean
  /**
   * Tabs to expose. Defaults to all four. Pass a subset to restrict the picker — e.g. the
   * Premade Decks tournament lobby uses `['saved', 'examples', 'paste']` (no Random).
   */
  tabs?: ReadonlyArray<Tab>
  /**
   * Optional deck-construction format the picker is constrained to. When set:
   *   - Saved decks are filtered to only those legal in this format.
   *   - Validation requests pass the format so per-card legality errors surface.
   * Null/undefined = no restriction.
   */
  format?: string | null
  /**
   * Optional controlled tab. Pass it together with {@link onTabChange} to hoist the picker's tab
   * out of the picker — the unified lobby does this so that "Random pool" on its **Cards** axis
   * and the picker's Random tab are the same control rather than two things that can disagree.
   * Leave both undefined and the picker owns its tab as before.
   */
  tab?: DeckPickerTab | undefined
  /** Fired for every tab change, whether the user clicked it or the picker moved itself. */
  onTabChange?: (tab: DeckPickerTab) => void
  /**
   * A saved deck to preselect, by name, once the library has hydrated.
   *
   * By *name* rather than id because that is what a saved setup can portably store — the unified
   * library already merges cloud and local decks on `name.toLowerCase()`, so a name survives signing
   * in where `cloud:7` would not. See `lobbyRecipe.ts`.
   *
   * Deliberately inert unless the picker is sitting on Saved with nothing chosen: it must never
   * fight a Random tab the caller asked for, nor overwrite a deck the player has already picked.
   */
  initialSavedDeckName?: string | undefined
  /**
   * Fired with the name of the selected saved deck, or null when the selection isn't one.
   *
   * This is how a lobby records *which* deck was played without holding the card list — the half of
   * `onDeckChange` a recipe needs and that one can't give, since a decklist has no identity.
   */
  onSavedDeckNameChange?: (name: string | null) => void
  /** A starter deck to preselect, by name, once the examples have loaded. Same guards as a saved one. */
  initialExampleName?: string | undefined
  /** Fired with the name of the selected starter deck, or null when the selection isn't one. */
  onExampleNameChange?: (name: string | null) => void
}

interface ExampleDeck {
  id: string
  name: string
  description: string
  /** A one-line tip on how to play it. */
  note?: string | null
  cards: Record<string, number>
  /** Deck format this example is built for. Null = no format hint. */
  format?: string | null
  /** Designated commander name for commander-shape examples. */
  commander?: string | null
  /** Preferred printing per card name (sparse). Picker loads these as pinned printings. */
  printings?: Record<string, PrintingRef> | null
  /** Preferred printing for the commander, when one is designated. */
  commanderPrinting?: PrintingRef | null
  /** The second commander of a partner pair, when the example has one. */
  secondCommander?: string | null
  /** Preferred printing for the second commander. */
  secondCommanderPrinting?: PrintingRef | null
}

type ValidationResult = DeckValidationResult

const ALL_TABS: ReadonlyArray<Tab> = ['saved', 'examples', 'paste', 'random']

/** Formats the server can't autobuild for; a Random seat there still gets a sealed pool. */
const COMMANDER_SHAPES = ['COMMANDER', 'BRAWL', 'STANDARD_BRAWL']

export function DeckPicker({
  onDeckChange,
  onValidityChange,
  commanderRules,
  onCommanderMissingChange,
  onPastedChange,
  onSetCodesChange,
  initialSetCode = null,
  initialSetCodes,
  availableSets = [],
  disabled = false,
  tabs = ALL_TABS,
  format = null,
  tab: controlledTab,
  onTabChange,
  initialSavedDeckName,
  onSavedDeckNameChange,
  initialExampleName,
  onExampleNameChange,
}: DeckPickerProps) {
  // Unified library: cloud decks (when signed in) + browser-only decks, each tagged with where it
  // lives. Selecting a cloud deck works the same as a local one because both carry their card list.
  const { decks, settled: decksSettled, reload: reloadDecks, removeDeck } = useUnifiedDecks()
  const { save: saveDeckRouted } = useSaveDeck()

  const showSaved = tabs.includes('saved')
  const showExamples = tabs.includes('examples')
  const showPaste = tabs.includes('paste')
  const showRandom = tabs.includes('random')

  // Under a constructed format the server builds a 60-card format-legal deck rather than opening
  // boosters; commander shapes build a singleton deck and pick a commander. Which builder runs is
  // what this decides — *not* whether the set choice matters, which it does either way (see
  // `randomDescription`).
  const isCommanderShape = format !== null && COMMANDER_SHAPES.includes(format.toUpperCase())
  const randomIsConstructed = format !== null && !isCommanderShape
  const needsCommander = commanderRules ?? isCommanderShape
  const formatLabel = format?.replace('_', ' ').toLowerCase() ?? ''
  const constructedSize = autoBuiltDeckSize(format)

  // Default tab: wherever a deck the caller named lives; else saved if available, else the starter
  // decks, else random, else paste. Starters before Random because landing there submits nothing:
  // Random's empty list *is* a deck, so defaulting to it quietly dealt a random deck to anyone with
  // no saved decks who merely opened the picker — in a lobby that then retitled itself "Random deck".
  const initialTab: Tab = initialExampleName && showExamples
    ? 'examples'
    : (decks.length > 0 || initialSavedDeckName) && showSaved
      ? 'saved'
      : showExamples
        ? 'examples'
        : showRandom
          ? 'random'
          : showPaste
            ? 'paste'
            : (tabs[0] ?? 'paste')
  const [uncontrolledTab, setUncontrolledTab] = useState<Tab>(() => initialTab)
  const tab = controlledTab ?? uncontrolledTab
  /**
   * Whether the opening tab was a *placeholder* rather than a decision.
   *
   * The deck library hydrates asynchronously, so on the first render `decks` is always empty and
   * {@link initialTab} falls through past `saved` — the picker's way of showing something rather than
   * an empty "My Decks". That placeholder is replaced by `saved` as soon as the list arrives.
   *
   * Random asked for *from outside* is the opposite: the landing wizard's "Random pool" and the
   * cross-kind recreate both hand the tab in through {@link DeckPickerProps.tab}, having already
   * promised the player a rolled pool. Before this the two were indistinguishable, so
   * "A friend → Random pool → Create lobby" opened a lobby sitting on My Decks — the picker
   * overwrote the answer the wizard had just collected.
   */
  const tabIsPlaceholder = useRef(controlledTab === undefined && !initialExampleName)
  const setTab = useCallback((next: Tab) => {
    tabIsPlaceholder.current = false
    setUncontrolledTab(next)
    onTabChange?.(next)
  }, [onTabChange])
  const listId = useId()
  const [pasteText, setPasteText] = useState('')
  // The commander picked by hand in the Paste tab, over whatever the text itself designates.
  const [commanderOverride, setCommanderOverride] = useState<CommanderOverride | null>(null)
  const [selectedSavedId, setSelectedSavedId] = useState<string | null>(null)
  const [selectedExampleId, setSelectedExampleId] = useState<string | null>(null)
  const [pendingName, setPendingName] = useState('')
  // Note, cover and supplementary decks riding along with whatever was opened into Paste (a saved deck
  // being edited, or a starter's tip), so re-saving it there doesn't strip them. A save replaces the
  // deck wholesale, and the pasted text has no room for any of these.
  const [pendingDetails, setPendingDetails] = useState<
    Pick<SavedDeck, 'note' | 'coverCard' | 'coverImageUri'> & SupplementaryDecks
  >({})
  const cards = useCardIndex()
  const [examples, setExamples] = useState<ExampleDeck[]>([])
  const [validation, setValidation] = useState<ValidationResult | null>(null)
  const [randomSetCodes, setRandomSetCodes] = useState<readonly string[]>(
    initialSetCodes ?? (initialSetCode ? [initialSetCode] : []),
  )
  const validateAbortRef = useRef<AbortController | null>(null)

  // The Random tab's set choice is both local (it drives the chips) and lifted (the lobby submits it),
  // so every change goes through one place rather than being duplicated per handler.
  const commitSetCodes = useCallback(
    (next: readonly string[]) => {
      setRandomSetCodes(next)
      onSetCodesChange?.(next)
    },
    [onSetCodesChange],
  )

  /**
   * What the server will actually do, given the lobby's format *and* the sets you picked.
   *
   * The set choice used to be hidden here whenever a constructed format was set, on the reasoning
   * that "the format defines the pool, not the boosters". That was only half true: the server passes
   * a human Random seat's `setCodes` straight into `ConstructedDeckGenerator.generate(setCodes,
   * format)` / `CommanderDeckGenerator.generate(setCodes, …)`, both of which narrow their pool to
   * those sets. So the capability was there and only the control was missing — which is why the AI
   * seat could be told "build a Pauper deck out of Innistrad" and you could not. Now both seats can,
   * and this sentence is what makes the difference visible rather than something you infer.
   */
  const pinnedSets = randomSetCodes.length > 0
  const setsPhrase = randomSetCodes
    .map((code) => availableSets.find((s) => s.code === code)?.name ?? code)
    .join(', ')
  const randomDescription = randomIsConstructed
    ? pinnedSets
      ? `A ${constructedSize}-card ${formatLabel}-legal deck, auto-built the moment the game starts from the
         ${formatLabel}-legal cards in ${setsPhrase}. Nothing to submit — just ready up.`
      : `A ${constructedSize}-card ${formatLabel}-legal deck, auto-built from the whole legal card pool the moment
         the game starts. Pick sets below to build it out of those instead.`
    : format !== null
      ? pinnedSets
        ? `A commander and a singleton deck in its colours, drawn from ${setsPhrase} the moment the
           game starts. Nothing to submit — just ready up.`
        : `A commander and a singleton deck in its colours, drawn from the whole legal card pool.
           Pick sets below to draw from those instead.`
      : pinnedSets
        ? `Eight boosters across ${setsPhrase}, auto-built into a 40-card deck the moment the game
           starts. Nothing else to submit — just ready up.`
        : `Eight boosters from one set chosen for you, auto-built into a 40-card deck the moment the
           game starts. Pick sets below to choose which.`

  // Re-hydrate on initial-set-code change (e.g. server-driven on reconnect).
  useEffect(() => {
    setRandomSetCodes(initialSetCodes ?? (initialSetCode ? [initialSetCode] : []))
  }, [initialSetCode, initialSetCodes])

  // Tell a controlling parent which tab we resolved to, so it starts in sync rather than having
  // to guess the default. Fires once; every later change goes through `setTab`.
  useEffect(() => {
    onTabChange?.(tab)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  // Replace the placeholder tab with `saved` once decks are hydrated, so users land on their own
  // list. Keyed on `decks.length`, so this only fires as the deck list arrives — a user who picks
  // another tab later stays on it, and so does a tab the caller asked for (see `tabIsPlaceholder`).
  useEffect(() => {
    if (tabIsPlaceholder.current && decks.length > 0 && tab !== 'saved' && showSaved) {
      setTab('saved')
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [decks.length])

  /**
   * Preselect the deck a saved setup asked for, once the library has arrived.
   *
   * Guarded on three things, each of which is a way this could otherwise do harm: only on the Saved
   * tab (so a promised Random pool is never overwritten), only with nothing already chosen (so a
   * player's own pick wins), and only while the name still matches something. A name that no longer
   * resolves simply leaves the picker where it was — the setup says so in its notes rather than
   * silently substituting a different deck.
   */
  const wantedSavedName = initialSavedDeckName?.trim().toLowerCase()
  useEffect(() => {
    if (!wantedSavedName || selectedSavedId !== null || tab !== 'saved') return
    const match = decks.find((d) => d.name.trim().toLowerCase() === wantedSavedName)
    if (match) setSelectedSavedId(match.id)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [wantedSavedName, decks, tab])

  /** Same as {@link wantedSavedName}, for a starter deck the launch panel picked. */
  const wantedExampleName = initialExampleName?.trim().toLowerCase()
  useEffect(() => {
    if (!wantedExampleName || selectedExampleId !== null || tab !== 'examples') return
    const match = examples.find((ex) => ex.name.trim().toLowerCase() === wantedExampleName)
    if (match) setSelectedExampleId(match.id)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [wantedExampleName, examples, tab])

  /**
   * An empty "My Decks" is a dead end — a blank box and a sentence pointing at the other tabs — so
   * someone with no decks of their own lands on the starter decks instead. Only once the library has
   * really settled (an empty list on the first render means "not loaded yet"), only from Saved, and
   * never over a saved deck the caller asked for.
   */
  const leftEmptySaved = useRef(false)
  useEffect(() => {
    if (leftEmptySaved.current || !decksSettled) return
    // Once: after the library has settled, the player's own clicks decide — including going back
    // to an empty My Decks to read its empty state.
    leftEmptySaved.current = true
    if (decks.length === 0 && tab === 'saved' && showExamples && !wantedSavedName) {
      setTab('examples')
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [decksSettled, decks.length, tab])

  useEffect(() => {
    onExampleNameChange?.(
      tab === 'examples' ? (examples.find((ex) => ex.id === selectedExampleId)?.name ?? null) : null,
    )
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [tab, selectedExampleId, examples])

  // Report the *identity* of the chosen deck, which `onDeckChange`'s card list cannot carry.
  useEffect(() => {
    onSavedDeckNameChange?.(
      tab === 'saved' ? (decks.find((d) => d.id === selectedSavedId)?.name ?? null) : null,
    )
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [tab, selectedSavedId, decks])

  // If the active tab gets removed (e.g. the Random tab is hidden), fall back.
  useEffect(() => {
    if (!tabs.includes(tab)) {
      setTab(tabs[0] ?? 'paste')
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [tabs])

  // Fetch the examples once (the card index is shared — see useCardIndex).
  useEffect(() => {
    let cancelled = false
    fetch('/api/decks/examples')
      .then((r) => (r.ok ? r.json() : []))
      .then((list: ExampleDeck[]) => {
        if (!cancelled) setExamples(list)
      })
      .catch(() => {})
    return () => {
      cancelled = true
    }
  }, [])

  const lookupCard = useMemo(() => catalogLookup(Object.values(cards)), [cards])
  const parsedPaste = useMemo(
    () => parseDeckText(pasteText, needsCommander ? lookupCard : undefined),
    [pasteText, needsCommander, lookupCard],
  )
  const pasteCommanders = useMemo(
    () => effectiveCommanders(parsedPaste.commanders, commanderOverride, parsedPaste.cards),
    [parsedPaste, commanderOverride],
  )

  // The deck list emitted to the parent based on the active tab.
  const currentDeck: Record<string, number> = useMemo(() => {
    switch (tab) {
      case 'random':
        return {}
      case 'paste':
        return parsedPaste.cards
      case 'saved': {
        const saved = decks.find((d) => d.id === selectedSavedId)
        if (!saved) return {}
        // Saved decks store the commander separately from `cards` (per the
        // `SavedDeck.commander` contract — and matching CR 903.6a). Merge it
        // back so consumers that just want "the full deck list" see all 100
        // cards. Quick Game / Premade-Decks tournament submission flows feed
        // the result straight into the lobby payload, so without this the
        // server would receive 99 cards and the commander would be missing.
        return mergeCommanderIntoCards(saved.cards, ...commandersOf(saved))
      }
      case 'examples':
        // A starter deck is played as-is, like a saved one; "Customize" is the way into Paste.
        return examples.find((ex) => ex.id === selectedExampleId)?.cards ?? {}
    }
  }, [tab, parsedPaste, decks, selectedSavedId, examples, selectedExampleId])

  // Auto-populate the Save-deck name from an Arena export's `Name <…>` line.
  // Only fills when the user hasn't typed something themselves, so we don't
  // trample manual edits when they re-paste or tweak the textarea.
  useEffect(() => {
    if (parsedPaste.deckName && pendingName.trim() === '') {
      setPendingName(parsedPaste.deckName)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [parsedPaste.deckName])

  // Commander designation. Saved decks and examples store one explicitly; a pasted list names it or
  // has it picked, and without Commander rules that card is simply one of the deck. Random has none.
  // A partner pair (CR 702.124) designates two; the first is `commander`, the second its partner.
  const currentCommanders: readonly string[] = useMemo(() => {
    if (tab === 'saved') {
      const saved = decks.find((d) => d.id === selectedSavedId)
      return saved ? commandersOf(saved) : []
    }
    if (tab === 'paste') return needsCommander ? pasteCommanders : []
    if (tab === 'examples') {
      const ex = examples.find((e) => e.id === selectedExampleId)
      return ex ? commandersOf(ex) : []
    }
    return []
  }, [tab, decks, selectedSavedId, needsCommander, pasteCommanders, examples, selectedExampleId])
  const currentCommander: string | null = currentCommanders[0] ?? null
  const currentSecondCommander: string | null = currentCommanders[1] ?? null
  const commanderMissing =
    needsCommander && tab !== 'random' && currentCommander === null && Object.keys(currentDeck).length > 0
  useEffect(() => {
    onCommanderMissingChange?.(commanderMissing)
  }, [commanderMissing, onCommanderMissingChange])
  const pasted = tab === 'paste' && Object.keys(currentDeck).length > 0
  useEffect(() => {
    onPastedChange?.(pasted)
  }, [pasted, onPastedChange])

  // The constructed sideboard ("outside the game", CR 400.11a) the wish effects fetch from.
  // Saved decks carry one (the deckbuilder persists it) and a pasted list carries whatever sat
  // under its `Sideboard` / `SB:` section; Random and Examples have none. The server ignores it
  // for Limited lobbies (those derive pool − maindeck) and uses it for constructed/premade ones.
  const currentSideboard: Record<string, number> = useMemo(() => {
    if (tab === 'saved') {
      const saved = decks.find((d) => d.id === selectedSavedId)
      return saved?.sideboard ?? {}
    }
    if (tab === 'paste') return parsedPaste.sideboard
    return {}
  }, [tab, decks, selectedSavedId, parsedPaste])

  // Attractions and sticker sheets: a saved deck's, or those of the deck being edited in Paste.
  const supplements = useMemo(() =>
    supplementaryDecks(
      tab === 'saved' ? decks.find(d => d.id === selectedSavedId) : tab === 'paste' ? pendingDetails : undefined,
    ),
  [tab, decks, selectedSavedId, pendingDetails])
  // The companion (CR 702.139): a saved deck's marked one, or a pasted list's `Companion` section —
  // kept only while it is still on the sideboard it rides on.
  const currentCompanion: string | null = useMemo(() => {
    const named = tab === 'saved'
      ? decks.find((d) => d.id === selectedSavedId)?.companion
      : tab === 'paste' ? parsedPaste.companion : undefined
    return named && (currentSideboard[named] ?? 0) > 0 ? named : null
  }, [tab, decks, selectedSavedId, parsedPaste, currentSideboard])

  // The format the chosen deck was built for: a saved deck's, else an example's. A pasted list
  // carries none — the server infers one from its legality.
  const currentFormat: string | null = useMemo(() => {
    if (tab === 'saved') return decks.find((d) => d.id === selectedSavedId)?.format ?? null
    if (tab === 'examples') return examples.find((ex) => ex.id === selectedExampleId)?.format ?? null
    return null
  }, [tab, decks, selectedSavedId, examples, selectedExampleId])

  // The art picked for the chosen deck: a saved deck's pins, or a starter's. A pasted list has none.
  const currentPrintings: Readonly<Record<string, PrintingRef>> = useMemo(() => {
    if (tab === 'saved') {
      const saved = decks.find((d) => d.id === selectedSavedId)
      return saved ? pinnedPrintingsOf(saved) : {}
    }
    if (tab === 'examples') {
      const ex = examples.find((e) => e.id === selectedExampleId)
      if (!ex) return {}
      return {
        ...ex.printings,
        ...(ex.commander && ex.commanderPrinting ? { [ex.commander]: ex.commanderPrinting } : {}),
        ...(ex.secondCommander && ex.secondCommanderPrinting
          ? { [ex.secondCommander]: ex.secondCommanderPrinting }
          : {}),
      }
    }
    return {}
  }, [tab, decks, selectedSavedId, examples, selectedExampleId])

  // Strip the commander out of `currentDeck` before crossing the network boundary. `currentDeck`
  // keeps the commander baked in so the totalCards display reads "100 cards" for a Commander
  // deck, but the server's `Deck.cards` is documented as the library only (CR 903.6a) — the
  // validator / lobby registrar adds the commander on top of `cards`. Sending both would count
  // the commander twice. Mirrors the equivalent strip in DeckbuilderPage.
  const deckListForServer = useMemo(
    () => stripCommanderFromCards(currentDeck, ...currentCommanders),
    [currentDeck, currentCommanders],
  )

  // Push the current deck up. We deliberately suppress empty emissions from non-Random tabs
  // so that landing on the Saved tab with nothing selected doesn't auto-submit `{}` to the
  // server — that would mark the player as "deck selected" with an empty deck and surface as
  // "Random Pool" in the lobby even though the user hasn't actually picked anything yet.
  // On the Random tab `{}` *is* the chosen deck (server generates a random pool), so emit it.
  useEffect(() => {
    if (tab !== 'random' && Object.keys(currentDeck).length === 0) return
    onDeckChange(
      deckListForServer, currentCommander, currentSideboard, currentSecondCommander, currentCompanion, currentFormat,
      currentPrintings, supplements,
    )
  }, [
    tab, currentDeck, deckListForServer, currentCommander, currentSecondCommander, currentSideboard, currentCompanion,
    currentFormat, currentPrintings, supplements, onDeckChange,
  ])

  // Server-side validation when the deck is non-empty.
  useEffect(() => {
    if (Object.keys(currentDeck).length === 0) {
      setValidation(null)
      onValidityChange?.(true) // Random / unset is "valid" — server will fill in.
      return
    }
    validateAbortRef.current?.abort()
    const ctrl = new AbortController()
    validateAbortRef.current = ctrl
    fetch('/api/decks/validate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        deckList: deckListForServer,
        ...(format ? { format } : {}),
        ...(needsCommander ? { commanderRules: true } : {}),
        ...(currentCommander ? { commander: currentCommander } : {}),
        ...(currentCommander && currentSecondCommander ? { secondCommander: currentSecondCommander } : {}),
        // A companion is checked against the deck on the same pass (CR 702.139).
        ...supplements,
        ...(currentCompanion ? { companion: currentCompanion, sideboard: currentSideboard } : {}),
      }),
      signal: ctrl.signal,
    })
      .then((r) => (r.ok ? r.json() : null))
      .then((result: ValidationResult | null) => {
        if (ctrl.signal.aborted) return
        setValidation(result)
        onValidityChange?.(result?.valid ?? false)
      })
      .catch(() => {
        if (!ctrl.signal.aborted) {
          // Network failure — fall back to permissive so we don't block play.
          setValidation(null)
          onValidityChange?.(true)
        }
      })
    return () => {
      ctrl.abort()
    }
  }, [
    currentDeck, deckListForServer, currentCommander, currentSecondCommander, currentCompanion, currentSideboard, supplements,
    onValidityChange, format, needsCommander,
  ])

  const stats = useMemo(() => computeDeckStats(currentDeck, cards), [currentDeck, cards])
  const totalCards = Object.values(currentDeck).reduce((a, b) => a + b, 0)
  // Shown under the paste box so a pasted `Sideboard` section is visibly accounted for rather
  // than looking dropped — it deliberately isn't part of `totalCards` (CR 400.11a).
  const pasteSideboardCount = useMemo(
    () => Object.values(parsedPaste.sideboard).reduce((a, b) => a + b, 0),
    [parsedPaste],
  )

  // The textarea can't show these, so say they are still coming along.
  const pasteSupplementText = [
    supplements.attractions && `${supplements.attractions.length} Attractions`,
    supplements.stickerSheets && `${supplements.stickerSheets.length} sticker sheets`,
  ].filter(Boolean).join(' and ')

  const handleCustomizeExample = (ex: ExampleDeck) => {
    setPasteText(formatDeckText(mergeCommanderIntoCards(ex.cards, ...commandersOf(ex)), undefined, null, commandersOf(ex)))
    setCommanderOverride(null)
    setPendingName(ex.name)
    setPendingDetails(ex.note ? { note: ex.note } : {})
    setTab('paste')
  }

  const selectedSaved = decks.find((d) => d.id === selectedSavedId)

  const handleEditSaved = (d: UnifiedDeck) => {
    setPasteText(
      formatDeckText(
        mergeCommanderIntoCards(d.cards, ...commandersOf(d)), d.sideboard, d.companion, commandersOf(d),
      ),
    )
    setCommanderOverride(null)
    setPendingName(d.name)
    setPendingDetails({
      ...(d.note ? { note: d.note } : {}),
      ...(d.coverCard ? { coverCard: d.coverCard } : {}),
      ...(d.coverImageUri ? { coverImageUri: d.coverImageUri } : {}),
      ...supplementaryDecks(d),
    })
    setTab('paste')
  }

  const handleSaveCurrent = async () => {
    if (!pendingName.trim() || Object.keys(currentDeck).length === 0) return
    // Routes to the account when signed in (then refresh so the new cloud deck appears), else local.
    const { id } = await saveDeckRouted({
      name: pendingName.trim(),
      // A saved deck keeps its commanders apart from `cards` (see `SavedDeck.commander`).
      cards: stripCommanderFromCards(currentDeck, ...pasteCommanders),
      ...(pasteCommanders[0] ? { commander: pasteCommanders[0] } : {}),
      ...(pasteCommanders[1] ? { secondCommander: pasteCommanders[1] } : {}),
      ...(Object.keys(currentSideboard).length > 0 ? { sideboard: currentSideboard } : {}),
      ...(currentCompanion ? { companion: currentCompanion } : {}),
      ...pendingDetails,
      ...supplements,
    })
    reloadDecks()
    setSelectedSavedId(id)
    setPendingName('')
    setPendingDetails({})
    setTab('saved')
  }

  // Server-authoritative legality. Single batched POST covers every saved deck; the result is
  // a deckId → format[] map keyed by format name (uppercase). Commander is merged in so
  // count-based format checks (e.g. exactly 100 for Commander) see the full deck — saved
  // decks keep the commander out of `cards` per `SavedDeck.commander`.
  const legalityInput = useMemo(() => {
    const out: LegalityDecks = {}
    for (const d of decks) {
      out[d.id] = { cards: mergeCommanderIntoCards(d.cards, ...commandersOf(d)), ...supplementaryDecks(d) }
    }
    return out
  }, [decks])
  const legalityMap = useDeckLegalFormats(legalityInput)

  // Examples are curated for a concrete format. Once the lobby chooses one, do not show untagged
  // or differently-shaped decks that the server will reject on submission.
  const visibleExamples = useMemo(() => {
    // With no format a lobby plays 60-card decks; a 100-card commander precon is not a starter
    // for that table, only for a Commander one.
    if (!format) return examples.filter((ex) => !COMMANDER_SHAPES.includes(ex.format?.toUpperCase() ?? ''))
    const target = format.toUpperCase()
    return examples.filter((ex) => ex.format?.toUpperCase() === target)
  }, [examples, format])

  // Saved decks filtered by the lobby's format (when set). While the legality response is in
  // flight we leave the unfiltered list visible so the picker doesn't briefly empty out.
  const visibleDecks = useMemo(() => {
    if (!format) return decks
    const target = format.toUpperCase()
    return decks.filter((d) => {
      const legal = legalityMap[d.id]
      if (!legal) return true
      return legal.includes(target)
    })
  }, [decks, format, legalityMap])

  return (
    <div className={styles.picker} data-tab={tab}>
      <div className={styles.tabs} role="tablist" aria-label="Where the deck comes from">
        {showSaved && <TabButton label="My Decks" count={decks.length || undefined} active={tab === 'saved'} onClick={() => setTab('saved')} disabled={disabled} />}
        {showExamples && <TabButton label="Starter" title="Starter decks — ready-made lists to play or customise" active={tab === 'examples'} onClick={() => setTab('examples')} disabled={disabled} />}
        {showPaste && <TabButton label="Paste" active={tab === 'paste'} onClick={() => setTab('paste')} disabled={disabled} />}
        {showRandom && <TabButton label="Random" active={tab === 'random'} onClick={() => setTab('random')} disabled={disabled} />}
      </div>

      <div className={styles.body}>
      <div className={styles.panel}>
        {tab === 'saved' && (
          <SavedDecksPanel
            decks={visibleDecks}
            catalog={cards}
            legalityMap={legalityMap}
            format={format}
            hiddenCount={decks.length - visibleDecks.length}
            selectedId={selectedSavedId}
            disabled={disabled}
            onSelect={setSelectedSavedId}
            onBrowse={showExamples ? () => setTab('examples') : undefined}
            onPaste={showPaste ? () => setTab('paste') : undefined}
            onDelete={(d) => {
              void removeDeck(d)
              if (selectedSavedId === d.id) setSelectedSavedId(null)
            }}
            onEdit={handleEditSaved}
          />
        )}

        {tab === 'examples' && (
          <ExampleDecksPanel
            examples={visibleExamples}
            showFormat={!format}
            catalog={cards}
            loading={examples.length === 0}
            disabled={disabled}
            selectedId={selectedExampleId}
            onSelect={setSelectedExampleId}
            onCustomize={handleCustomizeExample}
          />
        )}

        {tab === 'paste' && (
          <div className={styles.editor}>
            <div className={styles.editorHeader}>
              <label htmlFor={listId} className={styles.editorTitle}>Decklist</label>
              <HelpTip topicId="deck-import-export" label="Which decklists you can paste" size="sm" />
              {pasteSideboardCount > 0 && (
                <span className={styles.editorNote}>
                  Sideboard: {pasteSideboardCount} card{pasteSideboardCount === 1 ? '' : 's'}
                </span>
              )}
            </div>
            <textarea
              id={listId}
              value={pasteText}
              onChange={(e) => setPasteText(e.target.value)}
              disabled={disabled}
              className={styles.textarea}
              spellCheck={false}
              placeholder={needsCommander
                ? 'Paste a list from Moxfield, Archidekt, MTG Arena and others, or type one card per line:\n\nCommander\n1 Krenko, Mob Boss\n\nDeck\n1 Sol Ring\n35 Mountain'
                : 'Paste a list from MTG Arena, Moxfield, MTGO and others, or type one card per line:\n\n4 Lightning Bolt\n4 Goblin Guide\n20 Mountain\n\nSideboard\n2 Smash to Smithereens'}
            />
            {pasteSupplementText && (
              <p className={styles.editorSupplement}>
                This deck also brings {pasteSupplementText}.{' '}
                <button
                  type="button"
                  className={styles.inlineButton}
                  disabled={disabled}
                  onClick={() => setPendingDetails(({ attractions: _a, stickerSheets: _s, ...rest }) => rest)}
                >
                  Leave them out
                </button>
              </p>
            )}
            <div className={styles.actionsRow}>
              <input
                value={pendingName}
                onChange={(e) => setPendingName(e.target.value)}
                placeholder="Deck name"
                aria-label="Deck name"
                className={styles.nameInput}
                disabled={disabled}
              />
              <button
                type="button"
                onClick={handleSaveCurrent}
                disabled={disabled || !pendingName.trim() || Object.keys(currentDeck).length === 0}
                className={styles.saveButton}
              >
                Save deck
              </button>
            </div>
          </div>
        )}

        {tab === 'random' && (
          <>
            {/* The one tab whose answer is "nothing to do", which is exactly why it has to say so.
                It used to be a single grey line in a 220px box — indistinguishable from a panel
                that had failed to load, and the least convincing possible landing place for
                someone who has just answered "Random pool" in the wizard. */}
            <div className={styles.randomCard} data-testid="random-pool-panel">
              <span className={styles.randomDie} aria-hidden>🎲</span>
              <h3 className={styles.randomTitle}>The server builds your deck</h3>
              <p className={styles.randomBody}>{randomDescription}</p>
              <p className={styles.randomBody}>
                This covers your seat only. Your opponent can still bring a deck of their own.
              </p>
              {availableSets.length > 0 && (
                <div className={styles.randomSetRow}>
                  <label className={styles.helperText} style={{ flexShrink: 0 }}>Sets</label>
                  <SetSelector
                    sets={availableSets}
                    selectedCodes={randomSetCodes}
                    onToggleSet={(code) => {
                      commitSetCodes(
                        randomSetCodes.includes(code)
                          ? randomSetCodes.filter((selected) => selected !== code)
                          : [...randomSetCodes, code],
                      )
                    }}
                    onSelectRandom={() => {
                      const chosen = rollRandomSet(availableSets, randomSetCodes)
                      if (chosen) commitSetCodes([...randomSetCodes, chosen.code])
                    }}
                    disabled={disabled}
                    align="start"
                    emptyMeansRandom={!randomIsConstructed}
                    emptyLabel="Every set — the whole legal card pool"
                  />
                </div>
              )}
            </div>
          </>
        )}
      </div>

      {tab !== 'random' && (
        <aside className={styles.aside} aria-label="The chosen deck">
          {totalCards === 0 ? (
            <p className={styles.asideEmpty}>
              {tab === 'paste'
                ? 'Your deck’s colours, mana curve and legality show here as you paste.'
                : 'Pick a deck to see its colours, mana curve and legality.'}
            </p>
          ) : (
            <>
              {tab === 'paste' && (needsCommander || pasteCommanders.length > 0) && (
                <PasteCommanderPicker
                  cards={parsedPaste.cards}
                  lookup={lookupCard}
                  loading={Object.keys(cards).length === 0}
                  commanders={pasteCommanders}
                  required={needsCommander}
                  disabled={disabled}
                  onChange={(names) => setCommanderOverride({ over: parsedPaste.commanders, names })}
                />
              )}
              {tab === 'saved' && commanderMissing && selectedSaved && (
                <div className={styles.callout} role="status">
                  <strong>{selectedSaved.name} has no commander</strong>
                  <span>This lobby plays Commander rules, so the deck needs one.</span>
                  {showPaste && (
                    <button
                      type="button"
                      className={styles.emptyAction}
                      disabled={disabled}
                      onClick={() => handleEditSaved(selectedSaved)}
                    >
                      Choose its commander
                    </button>
                  )}
                </div>
              )}
              <DeckSummary
                validation={validation}
                totalCards={totalCards}
                stats={stats}
                missing={commanderMissing ? 'No commander' : undefined}
                compactOnSmallScreens
              />
            </>
          )}
        </aside>
      )}
      </div>
    </div>
  )
}

function TabButton({
  label, count, title, active, onClick, disabled,
}: { label: string; count?: number | undefined; title?: string; active: boolean; onClick: () => void; disabled?: boolean }) {
  return (
    <button
      className={`${styles.tab} ${active ? styles.tabActive : ''}`}
      onClick={onClick}
      disabled={disabled}
      type="button"
      role="tab"
      aria-selected={active}
      title={title}
    >
      {label}
      {count !== undefined && <span className={styles.tabCount}>{count}</span>}
    </button>
  )
}

/**
 * "My Decks" gallery. Same full-art {@link DeckTile} the deckbuilder's saved-deck browser
 * uses, so a deck looks identical wherever it's picked; clicking a tile selects it as the
 * deck to play, and hover exposes Edit (opens it in the Paste tab) / Delete.
 */
function SavedDecksPanel({
  decks, catalog, legalityMap, format, hiddenCount, selectedId, disabled, onSelect, onDelete, onEdit, onBrowse, onPaste,
}: {
  decks: UnifiedDeck[]
  catalog: Record<string, CardSummary>
  legalityMap: Record<string, string[]>
  format: string | null
  hiddenCount: number
  selectedId: string | null
  disabled: boolean
  onSelect: (id: string) => void
  onDelete: (d: UnifiedDeck) => void
  onEdit: (d: UnifiedDeck) => void
  onBrowse?: (() => void) | undefined
  onPaste?: (() => void) | undefined
}) {
  // Tile metadata per deck: count and pips with the commander folded back in, and the cover the
  // owner chose (else the rarest card) — see deckTileModel.
  const tiles = useMemo(
    () => decks.map((d) => ({ deck: d, ...deckTileModel(d, catalog) })),
    [decks, catalog],
  )

  if (decks.length === 0) {
    if (format && hiddenCount > 0) {
      return (
        <p className={styles.helperText}>
          None of your saved decks are legal in {labelForFormat(format.toUpperCase())}.
          Use the Paste tab to build one.
        </p>
      )
    }
    return (
      <div className={styles.emptyState}>
        <strong>No decks of your own yet</strong>
        <span>Build one in the Deckbuilder, or start from a ready-made list.</span>
        <div className={styles.emptyActions}>
          {onBrowse && <button type="button" className={styles.emptyAction} onClick={onBrowse}>Browse starter decks</button>}
          {onPaste && <button type="button" className={styles.emptyAction} onClick={onPaste}>Paste a list</button>}
        </div>
      </div>
    )
  }
  return (
    <>
      {format && hiddenCount > 0 && (
        <p className={styles.helperText}>
          Showing {decks.length} deck{decks.length === 1 ? '' : 's'} legal in {labelForFormat(format.toUpperCase())} ·
          hiding {hiddenCount} that {hiddenCount === 1 ? 'is not' : 'are not'} legal.
        </p>
      )}
      <div className={styles.deckGridScroll}>
        <div className={styles.deckGrid}>
          {tiles.map(({ deck, total, colors, hero }) => {
            // One chip only: the format the deck was saved as, else the first format it's legal in.
            // None when the lobby fixes the format: every deck listed fits it.
            const shownFormat = format ? null : deck.format ?? legalityMap[deck.id]?.[0] ?? null
            return (
              <DeckTile
                key={deck.id}
                name={deck.name}
                note={deck.note}
                total={total}
                colors={colors}
                hero={hero}
                format={shownFormat}
                formatTitle={
                  shownFormat
                    ? deck.format
                      ? `Saved as ${labelForFormat(shownFormat)}`
                      : `Legal in ${labelForFormat(shownFormat)}`
                    : undefined
                }
                selected={deck.id === selectedId}
                badge={deck.id === selectedId ? 'Selected' : undefined}
                storage={deck.online ? 'cloud' : 'local'}
                title={`Play with ${deck.name}`}
                disabled={disabled}
                onClick={() => onSelect(deck.id)}
                actions={
                  <>
                    <DeckTileActionButton
                      onClick={() => onEdit(deck)}
                      title="Edit in the Paste tab"
                      ariaLabel={`Edit ${deck.name}`}
                    >
                      ✎
                    </DeckTileActionButton>
                    <DeckTileActionButton
                      onClick={() => onDelete(deck)}
                      title="Delete"
                      ariaLabel={`Delete ${deck.name}`}
                      danger
                    >
                      ✕
                    </DeckTileActionButton>
                  </>
                }
              />
            )
          })}
        </div>
      </div>
    </>
  )
}

/**
 * Server-supplied starter decks, shown as the same art tiles as "My Decks" so both halves of
 * the picker read as one gallery. Clicking a tile selects it to play, exactly as on My Decks;
 * the hover ✎ copies it into the Paste tab to tweak and save.
 *
 * Clicking used to *load into Paste* — so choosing a starter deck threw you onto a textarea of
 * card names, which read as "now edit this" when all you wanted was to play it.
 */
function ExampleDecksPanel({
  examples, showFormat, catalog, loading, disabled, selectedId, onSelect, onCustomize,
}: {
  examples: ExampleDeck[]
  /** Off when the lobby fixes the format, which every deck listed then shares. */
  showFormat: boolean
  catalog: Record<string, CardSummary>
  loading: boolean
  disabled: boolean
  selectedId: string | null
  onSelect: (id: string) => void
  onCustomize: (ex: ExampleDeck) => void
}) {
  const tiles = useMemo(
    () =>
      examples.map((ex) => ({ example: ex, ...deckTileModel(ex, catalog) })),
    [examples, catalog],
  )
  if (tiles.length === 0) {
    return (
      <p className={styles.helperText}>
        {loading ? 'Loading starter decks…' : 'No starter decks for this format.'}
      </p>
    )
  }
  return (
    <div className={styles.deckGridScroll}>
      <div className={styles.deckGrid}>
        {tiles.map(({ example, total, colors, hero }) => (
          <DeckTile
            key={example.id}
            name={example.name}
            description={example.description}
            note={example.note ?? undefined}
            total={total}
            colors={colors}
            hero={hero}
            format={showFormat ? example.format ?? null : null}
            formatTitle={example.format ? `Built for ${labelForFormat(example.format)}` : undefined}
            selected={example.id === selectedId}
            badge={example.id === selectedId ? 'Selected' : undefined}
            title={`Play with ${example.name}`}
            disabled={disabled}
            onClick={() => onSelect(example.id)}
            actions={
              <DeckTileActionButton
                onClick={() => onCustomize(example)}
                title="Customize — copy into the Paste tab"
                ariaLabel={`Customize ${example.name}`}
              >
                ✎
              </DeckTileActionButton>
            }
          />
        ))}
      </div>
    </div>
  )
}

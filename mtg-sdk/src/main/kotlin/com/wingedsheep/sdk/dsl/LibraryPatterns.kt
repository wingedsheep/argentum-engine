package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.PipelineBuilder.Companion.namedPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Compare
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ChooseActionEffect
import com.wingedsheep.sdk.scripting.effects.ChooseOpponentForSourceEffect
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.effects.EmitManifestedDreadEventEffect
import com.wingedsheep.sdk.scripting.effects.EmitScriedEventEffect
import com.wingedsheep.sdk.scripting.effects.EmitSurveiledEventEffect
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.FilterCollectionEffect
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.ForEachPlayerEffect
import com.wingedsheep.sdk.scripting.effects.ForEachTargetEffect
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.GatherUntilMatchEffect
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.ScryEffect
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.effects.SearchText
import com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SelectionMode
import com.wingedsheep.sdk.scripting.effects.ShuffleLibraryEffect
import com.wingedsheep.sdk.scripting.effects.SurveilEffect
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Effect patterns for library manipulation: search, scry, surveil, mill,
 * reveal-until, look-at-top, shuffle-graveyard, and reorder operations.
 */
object LibraryPatterns {

    /**
     * Seek picks matching cards at random without searching, revealing or reordering
     * the library. Limit the pool before filtering for "among the top N cards".
     * Any subsequent shuffle is a separate instruction.
     */
    fun seek(filter: GameObjectFilter, count: Int = 1, top: Int? = null): CompositeEffect = namedPattern {
        val source = if (top == null) CardSource.FromZone(Zone.LIBRARY, Player.You) else CardSource.TopOfLibrary(top)
        val library = gather(source, lookAudience = LookAudience.None)
        val found = chooseRandom(count, library, filter)
        move(found, CardDestination.ToZone(Zone.HAND))
    }

    /** The cards the most recent [mill] put into the graveyard, as a typed handle. */
    val milled: CollectionSlot = CollectionSlot("milled")

    /** The cards the most recent [exileTop] exiled, as a typed handle. */
    val exiledTop: CollectionSlot = CollectionSlot("exiled_top")

    fun lookAtTopAndKeep(
        count: Int,
        keepCount: Int,
        keepDestination: CardDestination = CardDestination.ToZone(Zone.HAND),
        restDestination: CardDestination = CardDestination.ToZone(Zone.GRAVEYARD),
        revealed: Boolean = false,
        restOrder: CardOrder = CardOrder.Preserve,
        keepFaceDown: FaceDownMode? = null
    ): CompositeEffect = lookAtTopAndKeep(
        count = DynamicAmount.Fixed(count),
        keepCount = DynamicAmount.Fixed(keepCount),
        keepDestination = keepDestination,
        restDestination = restDestination,
        revealed = revealed,
        restOrder = restOrder,
        keepFaceDown = keepFaceDown
    )

    /**
     * "Look at the top [count], put [keepCount] in [keepDestination], rest to [restDestination]"
     * with optional [restOrder] (e.g. [CardOrder.Random] for "in a random order").
     *
     * Set [keepFaceDown] when the kept cards go to the battlefield face down — cloak
     * ([FaceDownMode.CLOAK], "look at the top five cards of your library, cloak two of them") or
     * manifest. It is the [MoveCollectionEffect.faceDown] mode of the keep move and nothing else.
     *
     * Labels are auto-derived from the destinations; override [selectedLabel]/[remainderLabel]
     * if a card's oracle text uses different wording.
     */
    fun lookAtTopAndKeep(
        count: DynamicAmount,
        keepCount: DynamicAmount,
        keepDestination: CardDestination = CardDestination.ToZone(Zone.HAND),
        restDestination: CardDestination = CardDestination.ToZone(Zone.GRAVEYARD),
        revealed: Boolean = false,
        restOrder: CardOrder = CardOrder.Preserve,
        keepFaceDown: FaceDownMode? = null,
        selectedLabel: String = defaultDestinationLabel(keepDestination),
        remainderLabel: String = defaultDestinationLabel(restDestination)
    ): CompositeEffect = namedPattern {
        val looked = gather(CardSource.TopOfLibrary(count), revealed, name = "looked")
        val (kept, rest) = chooseExactlySplit(
            keepCount, looked, name = "kept", remainderName = "rest",
            selectedLabel = selectedLabel, remainderLabel = remainderLabel
        )
        move(kept, keepDestination, faceDown = keepFaceDown)
        move(rest, restDestination, order = restOrder)
    }

    /**
     * Manifest the top [count] cards of the library (CR 701.40): each is put onto the battlefield
     * face down as a 2/2 creature. Manifested cards are turned face up by paying their mana cost,
     * only if the card is a creature card (the engine derives that turn-up cost at entry).
     *
     * Per CR 701.40e the cards are manifested one at a time — the move executor loops per card, so
     * each becomes its own face-down permanent.
     */
    fun manifest(count: DynamicAmount = DynamicAmount.Fixed(1)): CompositeEffect = namedPattern {
        val cards = gather(CardSource.TopOfLibrary(count), name = "manifested")
        move(cards, CardDestination.ToZone(Zone.BATTLEFIELD), faceDown = FaceDownMode.MANIFEST)
    }

    /**
     * "Manifest dread" (CR 701.62): look at the top two cards of your library, manifest one of
     * them (your choice), then put the other into your graveyard.
     *
     * The player looks at both cards privately, chooses which one to manifest (it becomes a
     * face-down 2/2), and the remainder is put into the graveyard. With fewer than two cards in
     * the library the gather simply yields what's there (one card → manifest it, nothing to the
     * graveyard; empty library → nothing happens).
     */
    fun manifestDread(markEntered: Boolean = false): CompositeEffect = namedPattern {
        val looked = gather(CardSource.TopOfLibrary(2), name = "manifestDreadLooked")
        val (manifested, graveyard) = chooseExactlySplit(
            1, looked, name = "manifestDreadManifested", remainderName = "manifestDreadGraveyard",
            selectedLabel = "Manifest (put onto the battlefield face down)",
            remainderLabel = "Put into your graveyard"
        )
        // A later step can find the manifested creatures across repeated choices (Valgavoth's Onslaught).
        move(
            manifested, CardDestination.ToZone(Zone.BATTLEFIELD),
            faceDown = FaceDownMode.MANIFEST, markEnteredViaSourceAbility = markEntered
        )
        toGraveyard(graveyard)
        // The event still fires if the library held fewer than two cards.
        run(EmitManifestedDreadEventEffect(graveyardCollection = graveyard.key))
    }

    private fun defaultDestinationLabel(destination: CardDestination): String = when (destination) {
        is CardDestination.ToZone -> when (destination.zone) {
            Zone.HAND -> "Put in hand"
            Zone.GRAVEYARD -> "Put in graveyard"
            Zone.EXILE -> "Exile"
            Zone.LIBRARY -> when (destination.placement) {
                ZonePlacement.Bottom -> "Put on bottom"
                ZonePlacement.Top -> "Put on top"
                else -> "Put in library"
            }
            Zone.BATTLEFIELD -> "Put onto the battlefield"
            else -> "Move"
        }
        is CardDestination.ToZoneExiledFrom -> "Put back where it came from"
    }

    /**
     * "[Look at|Reveal] the top [count] cards of your library. You may put [selection] card(s)
     * matching [filter] from among them [keepDestination]. Put the rest [restDestination]
     * [restOrder]." — Elvish Rejuvenator, Summoning Trap, Gather the Pack, Mayael the Anima, and
     * the ~90 other printings of the most-printed shape in the whole look-at-the-top family.
     *
     * One pipeline, and **every printed word that varies between those cards is a parameter of it**:
     *
     * | Printed words | Parameter |
     * |---|---|
     * | "Look at" / "Reveal" the top N | [revealed] — a public reveal or a private look |
     * | "a creature card" / "any number of Equipment cards" / "up to two permanent cards" | [selection] + [filter] |
     * | "into your hand" / "onto the battlefield" / "onto the battlefield tapped" | [keepDestination] |
     * | "and put **it**" — the kept card turned face up as it moves | [keepRevealed] |
     * | "Put the rest into your graveyard" / "on the bottom … in a random order" | [restDestination] + [restOrder] |
     *
     * [lookAtTopRevealMatchingToHand] is one point in that space and delegates here; it is kept
     * under its own name because "You may **reveal** a creature card from among them **and put it
     * into your hand**" is a distinct printed sentence, not because it is a distinct recipe.
     *
     * Both halves of the choice are shown ([SelectFromCollectionEffect.showAllCards]): the card told
     * the player to look at all [count] of them, so cards that do not match [filter] are displayed
     * and merely unselectable.
     */
    fun lookAtTopAndTakeMatching(
        count: DynamicAmount,
        filter: GameObjectFilter,
        prompt: String,
        selection: SelectionMode = SelectionMode.ChooseUpTo(DynamicAmount.Fixed(1)),
        revealed: Boolean = false,
        keepDestination: CardDestination = CardDestination.ToZone(Zone.HAND),
        keepRevealed: Boolean = false,
        restDestination: CardDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
        restOrder: CardOrder = CardOrder.Random
    ): CompositeEffect = namedPattern {
        val looked = gather(CardSource.TopOfLibrary(count), revealed, name = "looked")
        val (kept, rest) = chooseSplit(
            selection, looked, filter, prompt, name = "kept", remainderName = "rest", showAllCards = true
        )
        move(kept, keepDestination, revealed = keepRevealed)
        move(rest, restDestination, order = restOrder)
    }

    /**
     * "Look at the top [count] cards of your library. You may reveal a card matching [filter] from
     * among them and put it into your hand. Put the rest [restDestination] (defaults to the bottom
     * of your library) [restOrder] (defaults to a random order)." — Radagast the Brown / Star
     * Charter shape. The reveal is optional ([SelectionMode.ChooseUpTo] of 1), filtered, and the
     * selected card is revealed as it moves to hand.
     *
     * The "reveal it as it goes to hand" spelling of [lookAtTopAndTakeMatching], which is where
     * every other word of the sentence is a parameter. It builds the identical pipeline it always
     * has.
     */
    fun lookAtTopRevealMatchingToHand(
        count: Int,
        filter: GameObjectFilter,
        prompt: String,
        restDestination: CardDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
        restOrder: CardOrder = CardOrder.Random
    ): CompositeEffect = lookAtTopRevealMatchingToHand(DynamicAmount.Fixed(count), filter, prompt, restDestination, restOrder)

    /** [lookAtTopRevealMatchingToHand] with a count evaluated at resolution. */
    fun lookAtTopRevealMatchingToHand(
        count: DynamicAmount,
        filter: GameObjectFilter,
        prompt: String,
        restDestination: CardDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
        restOrder: CardOrder = CardOrder.Random
    ): CompositeEffect = lookAtTopAndTakeMatching(
        count = count,
        filter = filter,
        prompt = prompt,
        keepRevealed = true,
        restDestination = restDestination,
        restOrder = restOrder
    )

    /**
     * "Reveal the top [count] cards of your library. Put all cards matching [filter] from among them
     * into your hand and the rest [restDestination] (defaults to the bottom of your library)
     * [restOrder] (defaults to a random order)." — Marina Vendrell's enters-the-battlefield shape.
     *
     * Unlike [lookAtTopRevealMatchingToHand] (which lets the player keep *up to one* matching card),
     * this is a mandatory full reveal that automatically routes *every* matching card to hand via a
     * choice-free [FilterCollectionEffect] partition. The remainder keeps its original gather order
     * unless [restOrder] reshuffles it.
     */
    fun revealTopPutAllMatchingToHand(
        count: Int,
        filter: GameObjectFilter,
        restDestination: CardDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
        restOrder: CardOrder = CardOrder.Random
    ): CompositeEffect = revealTopPutAllMatchingToHand(DynamicAmount.Fixed(count), filter, restDestination, restOrder)

    /** [revealTopPutAllMatchingToHand] with a count evaluated at resolution. */
    fun revealTopPutAllMatchingToHand(
        count: DynamicAmount,
        filter: GameObjectFilter,
        restDestination: CardDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
        restOrder: CardOrder = CardOrder.Random
    ): CompositeEffect = namedPattern {
        val looked = gather(CardSource.TopOfLibrary(count), name = "looked")
        revealMatchesToHand(looked, filter, "kept", restDestination, restOrder, revealKept = false)
    }

    fun lookAtTopAndReorder(count: Int): CompositeEffect = lookAtTopAndReorder(DynamicAmount.Fixed(count))

    fun lookAtTopAndReorder(count: DynamicAmount): CompositeEffect = namedPattern {
        toLibraryTop(gather(CardSource.TopOfLibrary(count), name = "looked"))
    }

    /**
     * "Scry [count]" (CR 701.22). Returns the compact [ScryEffect] macro node; the engine expands
     * it to [scryPipeline] at execution time. A card whose effect *is* scry therefore serializes as
     * a single `{"type":"Scry"}` node rather than the unrolled pipeline (see [ScryEffect]).
     */
    fun scry(count: Int): ScryEffect = ScryEffect(count)

    /**
     * "Target player scries [count]" (CR 701.22) — a *player-scoped* scry. When [target] is the
     * effect's own controller this is identical to [scry] (returns the compact [ScryEffect] macro);
     * otherwise it expands to a [scryPipeline] whose gather/library-moves read the *target* player's
     * library and whose top/bottom decision is made by that player ([effectTargetToChooser]) — the
     * scry twin of [mill]`(count, target)`. Used by modal "• Target player scries N" modes (Bumi,
     * King of Three Trials), where the player is the chosen mode's local [EffectTarget.ContextTarget].
     */
    fun scry(count: Int, target: EffectTarget): Effect = when (target) {
        EffectTarget.Controller -> ScryEffect(count)
        else -> scryPipeline(count, scryPlayer(target), effectTargetToChooser(target))
    }

    /**
     * "Scry X" / "Target player scries X" with a *dynamic* count (CR 701.22) — X is only known at
     * resolution, e.g. Kozilek's Command's "Target player scries X, then draws a card." A [count]
     * that is already a [DynamicAmount.Fixed] collapses to the literal [scry]`(n, target)` (and so to
     * the compact [ScryEffect] macro for the controller). Otherwise it expands to the dynamic
     * [scryPipeline], keyed to [target]'s library and decided by that player, whose `ScriedEvent`
     * tail is gated on X > 0 — "scry 0" is no scry event (CR 701.22b), while an empty library with
     * X > 0 still is one (CR 701.22d).
     */
    fun scry(count: DynamicAmount, target: EffectTarget = EffectTarget.Controller): Effect = when (count) {
        is DynamicAmount.Fixed -> scry(count.amount, target)
        else -> when (target) {
            EffectTarget.Controller -> scryPipeline(count)
            else -> scryPipeline(count, scryPlayer(target), effectTargetToChooser(target))
        }
    }

    /** Map a scry [target] to the [Player] reference whose library is looked at (mirrors [mill]). */
    private fun scryPlayer(target: EffectTarget): Player = when (target) {
        EffectTarget.Controller -> Player.You
        is EffectTarget.ContextTarget -> Player.ContextPlayer(target.index)
        is EffectTarget.BoundVariable -> Player.BoundVariable(target.name, target.description)
        is EffectTarget.PlayerRef -> target.player
        else -> Player.You
    }

    /**
     * "Fateseal [count]" (CR 701.29a): look at the top [count] cards of an opponent's library, then
     * put any number of them on the bottom of that library in any order and the rest on top of that
     * library in any order. Mesmeric Sliver, Spin into Myth.
     *
     * Scry's shape aimed at an opponent's library, built from the same primitives but deliberately
     * *not* [scryPipeline]: fateseal isn't scry, so the gather carries no `isScry` flag (scry-amount
     * replacements don't apply) and no `ScriedEvent` tail fires "whenever you scry" triggers.
     *
     *  1. [ChooseOpponentForSourceEffect] fixes *which* opponent — "an opponent" is a choice made on
     *     resolution, not a target, and the same player's library must be both looked at and
     *     rearranged, which [Player.ChosenOpponent] guarantees. With one opponent it is forced and
     *     promptless.
     *  2. Gather the top [count] of that library, the controller splits them bottom/top, and the
     *     controller orders each pile (both are "in any order" for the fatesealing player).
     */
    fun fateseal(count: Int): CompositeEffect = namedPattern(descriptionOverride = "fateseal $count") {
        run(ChooseOpponentForSourceEffect(prompt = "Choose an opponent to fateseal"))
        val cards = gather(CardSource.TopOfLibrary(DynamicAmount.Fixed(count), Player.ChosenOpponent), name = "fatesealed")
        val (bottom, top) = chooseAnyNumberSplit(
            cards, Chooser.Controller, name = "toBottom", remainderName = "toTop",
            prompt = "Fateseal $count: choose cards to put on the bottom of that player's library",
            selectedLabel = "Put on bottom", remainderLabel = "Put on top"
        )
        toLibraryBottom(bottom, Player.ChosenOpponent, CardOrder.ControllerChooses)
        toLibraryTop(top, Player.ChosenOpponent, CardOrder.ControllerChooses)
    }

    /**
     * "Surveil [count]" (CR 701.25). Returns the compact [SurveilEffect] macro node; the engine
     * expands it to [surveilPipeline] at execution time (see [SurveilEffect]).
     */
    fun surveil(count: Int): SurveilEffect = SurveilEffect(count)

    /**
     * "Surveil X" with a dynamic count (CR 701.25) — e.g. Spider-Man Noir's "surveil X, where X is
     * the number of counters on it." There is no compact macro node for a dynamic surveil (the
     * [SurveilEffect] macro only carries a literal), so this expands straight to the same
     * Gather → Select → Move graveyard/top → emit `SurveiledEvent` pipeline as [surveilPipeline],
     * with the look/select amounts driven by [count]. Mirrors the dynamic [lookAtTopAndReorder]
     * overload.
     */
    fun surveil(count: DynamicAmount): CompositeEffect = surveilPipeline(count)

    /**
     * "Surveil [count]" that remembers which cards it put into the graveyard, stored under
     * [storeGraveyardAs] for a later "if you put a card … into your graveyard this way" clause
     * (Enlightened Confidant). Same expanded pipeline as [surveilPipeline] — `SurveiledEvent`
     * included — with the graveyard move recording the cards it moved.
     */
    fun surveil(count: Int, storeGraveyardAs: String): CompositeEffect =
        surveilPipeline(count, storeGraveyardAs)

    /**
     * Expand a library *macro effect* ([ScryEffect] / [SurveilEffect]) to its underlying
     * Gather → Select → Move pipeline, or return `null` if [effect] is not a library macro.
     *
     * Single source of truth for the macro → pipeline mapping. The engine's `ScryExecutor` /
     * `SurveilExecutor` use it to execute the macro, and any effect-tree walker that needs to see
     * the inner gather/select nodes (e.g. `TriggerProcessor`'s selection-amount probe) expands
     * through here rather than re-deriving the pipeline.
     */
    fun expandMacro(effect: Effect): CompositeEffect? = when (effect) {
        is ScryEffect -> scryPipeline(effect.count)
        is SurveilEffect -> surveilPipeline(effect.count)
        else -> null
    }

    /**
     * The expanded scry pipeline (Gather → Select → Move top/bottom → emit `ScriedEvent`). Public
     * so the engine's scry macro executor can build and delegate to it; card definitions should use
     * [scry] / [com.wingedsheep.sdk.dsl.Effects.Scry] instead.
     */
    fun scryPipeline(
        count: Int,
        player: Player = Player.You,
        chooser: Chooser = Chooser.Controller
    ): CompositeEffect = scrySteps(
        count = DynamicAmount.Fixed(count),
        player = player,
        chooser = chooser,
        // Fire "Whenever you scry" triggers (CR 701.22) after the pipeline finishes.
        // The event count is the actual size of the "scried" gather collection at
        // resolution time, not the literal N (handles library-smaller-than-N). Per
        // CR 701.22d the trigger still fires when the library was empty and zero
        // cards were looked at, so the tail emits unconditionally — it is only
        // omitted for a literal "scry 0" (CR 701.22b: no scry event occurs).
        tail = if (count > 0) EmitScriedEventEffect(player = player) else null
    )

    /**
     * The expanded scry pipeline with a *dynamic* look count — twin of the literal [scryPipeline].
     * Whether X is 0 is only known at resolution, so the `ScriedEvent` tail is gated on X > 0
     * instead of being omitted (CR 701.22b); the event still carries the real gathered size.
     */
    fun scryPipeline(
        count: DynamicAmount,
        player: Player = Player.You,
        chooser: Chooser = Chooser.Controller
    ): CompositeEffect = scrySteps(
        count = count,
        player = player,
        chooser = chooser,
        tail = positiveCountGate(count, EmitScriedEventEffect(player = player))
    )

    private fun scrySteps(
        count: DynamicAmount,
        player: Player,
        chooser: Chooser,
        tail: Effect?
    ): CompositeEffect = namedPattern {
        // Replacements can enlarge the gather. The split always sees the full result.
        val cards = gather(CardSource.TopOfLibrary(count, player, isScry = true), name = "scried")
        val (bottom, top) = chooseAnyNumberSplit(
            cards, chooser, name = "toBottom", remainderName = "toTop",
            prompt = scryPrompt(count, player, chooser),
            selectedLabel = "Put on bottom", remainderLabel = "Put on top"
        )
        toLibraryBottom(bottom, player, CardOrder.Preserve)
        toLibraryTop(top, player, if (chooser == Chooser.Controller) CardOrder.ControllerChooses else CardOrder.OwnerChooses)
        if (tail != null) run(tail)
    }

    /**
     * The scry pick's prompt — "Scry 2: choose cards to put on the bottom of your library" — so the
     * decision says which keyword action it is and what a selected card means. The library is named
     * from the chooser's side: a target or triggering player who scries is choosing for their own.
     */
    private fun scryPrompt(count: DynamicAmount, player: Player, chooser: Chooser): String {
        val library = when (chooser) {
            Chooser.Controller -> "${player.possessive} library"
            Chooser.TargetPlayer, Chooser.TriggeringPlayer -> "your library"
            else -> "the library"
        }
        return "${keywordAction("Scry", count)}: choose cards to put on the bottom of $library"
    }

    /** The surveil pick's prompt — "Surveil 1: choose cards to put into your graveyard". */
    private fun surveilPrompt(count: DynamicAmount): String =
        "${keywordAction("Surveil", count)}: choose cards to put into your graveyard"

    /**
     * A keyword action with its number as printed — "Scry 2", "Scry X" — or bare when the count is
     * some other resolution-time amount whose wording doesn't fit after the keyword.
     */
    private fun keywordAction(keyword: String, count: DynamicAmount): String = when (count) {
        is DynamicAmount.Fixed -> "$keyword ${count.amount}"
        DynamicAmount.XValue -> "$keyword X"
        else -> keyword
    }

    /**
     * Run a keyword action's event [tail] only when its dynamic [count] resolves above zero — "scry 0"
     * / "surveil 0" is no event at all (CR 701.22b / 701.25c).
     */
    private fun positiveCountGate(count: DynamicAmount, tail: Effect): Effect = GatedEffect(
        gate = Gate.WhenCondition(Compare(count, ComparisonOperator.GT, DynamicAmount.Fixed(0))),
        then = tail
    )

    /**
     * The expanded surveil pipeline (Gather → Select → Move graveyard/top → emit `SurveiledEvent`).
     * Public so the engine's surveil macro executor can build and delegate to it; card definitions
     * should use [surveil] / [com.wingedsheep.sdk.dsl.Effects.Surveil] instead.
     */
    fun surveilPipeline(count: Int, storeGraveyardAs: String? = null): CompositeEffect =
        surveilSteps(DynamicAmount.Fixed(count), storeGraveyardAs, if (count > 0) EmitSurveiledEventEffect() else null)

    /** A positive count emits the event even when the library is empty. */
    fun surveilPipeline(count: DynamicAmount): CompositeEffect =
        surveilSteps(count, null, positiveCountGate(count, EmitSurveiledEventEffect()))

    private fun surveilSteps(count: DynamicAmount, storeGraveyardAs: String?, tail: Effect?): CompositeEffect =
        namedPattern {
            val cards = gather(CardSource.TopOfLibrary(count, isSurveil = true), name = "surveiled")
            val (graveyard, top) = chooseAnyNumberSplit(
                cards, name = "toGraveyard", remainderName = "toTop",
                prompt = surveilPrompt(count),
                selectedLabel = "Put in graveyard", remainderLabel = "Put on top"
            )
            move(graveyard, CardDestination.ToZone(Zone.GRAVEYARD), storeMovedAs = storeGraveyardAs?.let(::CollectionSlot))
            toLibraryTop(top)
            if (tail != null) run(tail)
        }

    fun searchLibrary(
        filter: GameObjectFilter = GameObjectFilter.Any,
        count: Int = 1,
        destination: SearchDestination = SearchDestination.HAND,
        entersTapped: Boolean = false,
        shuffleAfter: Boolean = true,
        reveal: Boolean = false
    ): CompositeEffect = searchLibrary(filter, DynamicAmount.Fixed(count), destination, entersTapped, shuffleAfter, reveal)

    fun searchLibrary(
        filter: GameObjectFilter = GameObjectFilter.Any,
        count: DynamicAmount,
        destination: SearchDestination = SearchDestination.HAND,
        entersTapped: Boolean = false,
        shuffleAfter: Boolean = true,
        reveal: Boolean = false
    ): CompositeEffect = search(
        CardSource.FromZone(Zone.LIBRARY, Player.You, filter), listOf(Zone.LIBRARY),
        filter, count, destination.toZone(entersTapped), reveal, shuffleAfter
    )

    fun searchMultipleZones(
        zones: List<Zone>,
        filter: GameObjectFilter = GameObjectFilter.Any,
        count: Int = 1,
        destination: SearchDestination = SearchDestination.BATTLEFIELD,
        entersTapped: Boolean = false,
        reveal: Boolean = false
    ): CompositeEffect = search(
        CardSource.FromMultipleZones(zones, Player.You, filter), zones,
        filter, DynamicAmount.Fixed(count), destination.toZone(entersTapped), reveal, shuffleAfter = true
    )

    private fun search(
        source: CardSource,
        zones: List<Zone>,
        filter: GameObjectFilter,
        count: DynamicAmount,
        destination: CardDestination.ToZone,
        reveal: Boolean,
        shuffleAfter: Boolean
    ): CompositeEffect = namedPattern {
        val library = Zone.LIBRARY in zones
        val available = gather(source, name = "searchable", search = library)
        val where = SearchText.zones(Player.You, zones)
        val placement = requireNotNull(SearchText.destination(destination.zone, destination.placement))
        val found = chooseCount(
            available, count, optional = zones.any { it.isHidden }, name = "found",
            prompt = "Search $where for ${SearchText.counted(filter, count)} to put $placement",
            selectedLabel = "Put $placement"
        )
        // Putting a card on top must survive the shuffle. Other destinations move first.
        val shuffle = library && shuffleAfter
        val onTop = destination.placement == ZonePlacement.Top
        if (shuffle && onTop) run(ShuffleLibraryEffect())
        move(found, destination, revealed = reveal)
        if (shuffle && !onTop) run(ShuffleLibraryEffect())
        // A library was searched even if nothing was found.
        if (library) run(EmitLibrarySearchedEventEffect)
    }

    /**
     * "[You may] search your library and/or graveyard for [filter] and put it [destination]. If you
     * search your library this way, shuffle." — the M21 planeswalker-deck tutors (Basri's Aegis,
     * Garruk's Warsteed) and The Hunger Tide Rises.
     *
     * "And/or" is a choice of which zones to search, made as the effect resolves — a
     * [ChooseActionEffect], not a modal (a top-level modal would be chosen at cast or trigger
     * time) — picking library, graveyard or both, and each option is [searchMultipleZones] over those
     * zones — which shuffles and fires "searches their library" triggers (CR 701.23) only when the
     * library is among them. A graveyard-only search therefore neither shuffles nor counts as
     * searching a library. [optional] adds a "Don't search" option for the "you may" wording, so
     * declining is one choice in the same prompt rather than a separate yes/no.
     */
    fun searchLibraryAndOrGraveyard(
        filter: GameObjectFilter = GameObjectFilter.Any,
        count: Int = 1,
        destination: SearchDestination = SearchDestination.HAND,
        entersTapped: Boolean = false,
        reveal: Boolean = false,
        optional: Boolean = false
    ): Effect {
        fun search(zones: List<Zone>) =
            searchMultipleZones(zones, filter, count, destination, entersTapped, reveal)
        return Effects.ChooseAction(
            listOfNotNull(
                EffectChoice("Search your library", search(listOf(Zone.LIBRARY))),
                EffectChoice("Search your graveyard", search(listOf(Zone.GRAVEYARD))),
                EffectChoice("Search your library and graveyard", search(listOf(Zone.LIBRARY, Zone.GRAVEYARD))),
                if (optional) EffectChoice("Don't search", Effects.Nothing) else null
            )
        )
    }

    fun revealUntilNonlandDealDamage(target: EffectTarget): CompositeEffect = namedPattern {
        val (nonland, revealed) = gatherUntilMatch(
            GameObjectFilter.Nonland, matchName = "nonland", revealedName = "allRevealed"
        )
        reveal(revealed)
        run(Effects.DealDamage(DynamicAmounts.manaValueOf(nonland), target))
        toLibraryBottom(revealed)
    }

    /**
     * "Reveal cards from the top of your library until you reveal [count] card(s) matching
     * [filter]. Put those cards into your hand and the rest [restDestination] (defaults to the
     * bottom of your library) [restOrder] (defaults to a random order)." — Spinner of Souls /
     * Wirewood Herald at the default `count = 1`, Fathom Trawl at three.
     *
     * The [filter] partition is reused twice: [GatherUntilMatchEffect] stops the reveal once
     * [count] matches have been revealed, then a [FilterCollectionEffect] over every revealed
     * card splits the matches (→ hand) from the cards revealed alongside them
     * (→ [restDestination]). If the library empties before [count] matches are found, every
     * match found so far still goes to hand and the rest go to the rest destination — Fathom
     * Trawl's 2007-10-01 ruling.
     */
    fun revealUntilMatchToHand(
        filter: GameObjectFilter,
        restDestination: CardDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
        restOrder: CardOrder = CardOrder.Random,
        count: DynamicAmount = DynamicAmount.Fixed(1)
    ): CompositeEffect = namedPattern {
        val revealed = gatherUntilMatch(
            filter, count = count, matchName = "ignored", revealedName = "revealed"
        ).revealed
        revealMatchesToHand(revealed, filter, "matchedToHand", restDestination, restOrder, revealKept = true)
    }

    private fun PipelineBuilder.revealMatchesToHand(
        cards: CollectionSlot,
        filter: GameObjectFilter,
        keepName: String,
        restDestination: CardDestination,
        restOrder: CardOrder,
        revealKept: Boolean
    ) {
        reveal(cards)
        val (matches, rest) = filterSplit(cards, filter, name = keepName, restName = "rest")
        toHand(matches, revealed = revealKept)
        move(rest, restDestination, order = restOrder)
    }

    fun revealUntilNonlandDealDamageEachTarget(): ForEachEffect =
        ForEachTargetEffect(revealUntilNonlandDealDamage(EffectTarget.ContextTarget(0)).effects)

    /**
     * "Divvy" pattern (Fact or Fiction shape, CR 700.3): reveal cards from the top
     * of the controller's library, **an opponent partitions them into two piles**,
     * then **the controller chooses which pile is the "keep" pile**; that pile
     * goes to [keepZone] and the other to [otherZone].
     *
     * Two pauses, two players:
     *  1. Opponent — `SelectFromCollection` over `revealed` → `pileA` + `pileB`.
     *     Empty piles are legal (CR 700.3d).
     *  2. Controller — `ChoosePile` between `pileA` and `pileB` → `keepPile` +
     *     `otherPile`.
     *
     * Then `MoveCollection` routes each pile to its zone.
     */
    fun factOrFiction(
        count: Int = 5,
        keepZone: Zone = Zone.HAND,
        otherZone: Zone = Zone.GRAVEYARD,
        keepLabel: String = "Hand",
        otherLabel: String = "Graveyard"
    ): CompositeEffect = namedPattern {
        val revealed = gather(CardSource.TopOfLibrary(count), revealed = true, name = "revealed")
        val (a, b) = chooseAnyNumberSplit(
            revealed, chooser = Chooser.Opponent, name = "pileA", remainderName = "pileB",
            selectedLabel = "Pile 1", remainderLabel = "Pile 2", alwaysPrompt = true,
            prompt = "Separate the revealed cards into two piles. The cards you select form Pile 1; the rest form Pile 2."
        )
        val (keep, other) = choosePile(
            a, b, chosenName = "keepPile", otherName = "otherPile",
            prompt = "Choose which pile goes to your $keepLabel; the other goes to your $otherLabel."
        )
        move(keep, CardDestination.ToZone(keepZone))
        move(other, CardDestination.ToZone(otherZone))
    }

    fun mill(count: Int, target: EffectTarget = EffectTarget.Controller): CompositeEffect =
        mill(DynamicAmount.Fixed(count), target)

    fun mill(count: DynamicAmount, target: EffectTarget = EffectTarget.Controller): CompositeEffect = namedPattern {
        mill(count, effectTargetToPlayer(target), name = milled.key)
    }

    /**
     * Exile the top [count] cards of a player's library — "exiles the top N cards of their
     * library" (Malboro). Same Gather → Move pipeline as [mill], but the destination is exile
     * rather than the graveyard. Defaults to the controller; pass a [target] (e.g. a
     * `Player.You` rebind under `Effects.ForEachPlayer(Player.EachOpponent, …)`) to exile another
     * player's library top.
     */
    fun exileTop(count: Int, target: EffectTarget = EffectTarget.Controller): CompositeEffect =
        exileTop(DynamicAmount.Fixed(count), target)

    fun exileTop(count: DynamicAmount, target: EffectTarget = EffectTarget.Controller): CompositeEffect = namedPattern {
        val player = effectTargetToPlayer(target)
        val cards = gather(CardSource.TopOfLibrary(count, player), name = exiledTop.key)
        exile(cards, player)
    }

    /**
     * Ante the top card of a player's library — put it into the ante (CR 407.4): "ante the top
     * card of your library" (Contract from Below), "each player antes the top card of their
     * library" (Demonic Attorney, under `Effects.ForEachPlayer`). Same Gather → Move pipeline as
     * [exileTop], destination [Zone.ANTE]. Only the owner can ante a card (407.4), which a
     * library top always satisfies. Only meaningful in a game played for ante — the only games
     * these cards are legal in (407.3).
     */
    fun anteTop(target: EffectTarget = EffectTarget.Controller): CompositeEffect = namedPattern {
        val player = effectTargetToPlayer(target)
        val card = gather(CardSource.TopOfLibrary(1, player), name = "anted_top")
        move(card, CardDestination.ToZone(Zone.ANTE, player))
    }

    fun shuffleGraveyardIntoLibrary(target: EffectTarget): CompositeEffect = namedPattern {
        val player = effectTargetToPlayer(target)
        val cards = gather(CardSource.FromZone(Zone.GRAVEYARD, player), name = "graveyardCards")
        move(cards, CardDestination.ToZone(Zone.LIBRARY, player, ZonePlacement.Shuffled))
    }

    /**
     * "Each player searches their library for [count] card(s) matching [filter], reveals them,
     * puts them into their hand, then shuffles." Per-player Gather → Select → Move → Shuffle.
     */
    fun eachPlayerSearchesLibrary(
        filter: GameObjectFilter,
        count: DynamicAmount
    ): ForEachEffect = ForEachPlayerEffect(
        players = Player.Each,
        effects = searchLibrary(filter, count, reveal = true).effects
    )
}

package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.BendType
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.ControlChangeDirection
import com.wingedsheep.sdk.scripting.DrawStepFirstCard
import com.wingedsheep.sdk.scripting.AttackedDefenders
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.EventPattern.*
import com.wingedsheep.sdk.scripting.LifeChangeCause
import com.wingedsheep.sdk.scripting.ExploreReveal
import com.wingedsheep.sdk.scripting.OnceOnlyAbilityKind
import com.wingedsheep.sdk.scripting.AbilityTriggerCause
import com.wingedsheep.sdk.scripting.TapSymbolInCost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TapReason
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.TriggerSpec
import com.wingedsheep.sdk.scripting.ZoneChangeCause
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.events.DamagePredicate
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.references.Player

/**
 * The trigger vocabulary: a trigger is written the way its Oracle text reads — a **subject**, then
 * a **verb**.
 *
 * ```kotlin
 * Triggers.self.enters()                                    // When this creature enters
 * Triggers.another(Creature.youControl()).dies()            // Whenever another creature you control dies
 * Triggers.a(Land.youControl()).enters()                    // Whenever a land you control enters
 * Triggers.attached.attacks()                               // Whenever equipped creature attacks
 * Triggers.oneOrMore(Creature.youControl()).die()           // Whenever one or more creatures you control die
 * Triggers.you.casts(GameObjectFilter.Noncreature)          // Whenever you cast a noncreature spell
 * Triggers.anOpponent.draws()                               // Whenever an opponent draws a card
 * Triggers.you.beginningOf(Step.UPKEEP)                     // At the beginning of your upkeep
 * ```
 *
 * **The subject decides the [TriggerBinding]**, so a card never passes one:
 *
 * | Subject | Printed wording | Binding |
 * |---|---|---|
 * | [self] | "this creature", "~", "this card" | [TriggerBinding.SELF] |
 * | [attached] | "enchanted creature", "equipped creature", "fortified land" | [TriggerBinding.ATTACHED] |
 * | [a] | "a creature you control", "a player's creature" | [TriggerBinding.ANY] |
 * | [another] | "another creature you control" | [TriggerBinding.OTHER] |
 * | [oneOrMore] / [oneOrMoreOther] | "one or more creatures …" (a batch, CR 603.2c) | [TriggerBinding.ANY] |
 * | [you] / [anOpponent] / [anyPlayer] / [chosenOpponent] | a player does something | [TriggerBinding.ANY] |
 *
 * "A" vs "another" is load-bearing: a landfall trigger on a *land* only sees itself enter under
 * [a]. Pick the subject the Oracle text prints.
 *
 * Every verb lowers to the same [TriggerSpec] (an [EventPattern] plus a binding) the engine reads;
 * this object is authoring vocabulary only. A verb whose event cannot carry the subject's filter
 * rejects a filtered subject instead of dropping the filter.
 */
object Triggers {
    fun votingFinished(): TriggerSpec = TriggerSpec(VotingFinished, TriggerBinding.ANY)


    /** "this creature / this permanent / this card" — [TriggerBinding.SELF]. */
    val self: ObjectTriggerSubject = ObjectTriggerSubject(null, TriggerBinding.SELF)

    /** "enchanted / equipped creature", "fortified land" (the permanent this Aura, Equipment or Fortification is attached to) — [TriggerBinding.ATTACHED]. */
    val attached: ObjectTriggerSubject = ObjectTriggerSubject(null, TriggerBinding.ATTACHED)

    /**
     * "a [filter]" — any matching object, the source included — [TriggerBinding.ANY]. The filter's
     * "you control" resolves against the controller of the permanent bearing the trigger. Leave
     * [filter] out for an unrestricted subject ("whenever a creature attacks" on an event that
     * already means creatures).
     */
    fun a(filter: GameObjectFilter? = null): ObjectTriggerSubject = ObjectTriggerSubject(filter, TriggerBinding.ANY)

    /** "another [filter]" — any matching object except the source — [TriggerBinding.OTHER]. */
    fun another(filter: GameObjectFilter? = null): ObjectTriggerSubject =
        ObjectTriggerSubject(filter, TriggerBinding.OTHER)

    /**
     * "one or more [filter]" — a batching trigger (CR 603.2c) that fires once per simultaneous
     * batch, not once per object.
     */
    fun oneOrMore(filter: GameObjectFilter): BatchTriggerSubject = BatchTriggerSubject(filter, excludeSource = false)

    /** "one or more other [filter]" — [oneOrMore] with the source's own membership in the batch excluded. */
    fun oneOrMoreOther(filter: GameObjectFilter): BatchTriggerSubject = BatchTriggerSubject(filter, excludeSource = true)

    /** "you" — the controller of the permanent bearing the trigger. */
    val you: PlayerTriggerSubject = PlayerTriggerSubject(Player.You)

    /** "an opponent" — fires for each opponent that does it; "that player" is `Player.TriggeringPlayer`. */
    val anOpponent: PlayerTriggerSubject = PlayerTriggerSubject(Player.EachOpponent)

    /** "a player" / "each player" — any player, you included. */
    val anyPlayer: PlayerTriggerSubject = PlayerTriggerSubject(Player.Each)

    /** "the chosen opponent" — the player recorded under `ChoiceSlot.OPPONENT` as the source entered (The Rack). */
    val chosenOpponent: PlayerTriggerSubject = PlayerTriggerSubject(Player.ChosenOpponent)

    /** Any other player reference as the subject. Prefer the named subjects above. */
    fun player(player: Player): PlayerTriggerSubject = PlayerTriggerSubject(player)

    /**
     * "Whenever day becomes night or night becomes day" (CR 731.1a) — a game-level event with no
     * subject, so it has no subject/verb spelling. Never fires for the game's first designation.
     */
    val dayBecomesNightOrNightBecomesDay: TriggerSpec =
        TriggerSpec(event = DayNightChangedEvent, binding = TriggerBinding.ANY)

    /** A single trigger, sharing limits and modes even when the atoms watch different subjects. */
    fun or(first: TriggerSpec, second: TriggerSpec, vararg others: TriggerSpec): TriggerSpec {
        val atoms = (listOf(first, second) + others).flatMap { spec ->
            val event = spec.event
            if (event is AnyOf) event.events.mapIndexed { index, atom -> atom to event.bindingAt(index, spec.binding) }
            else listOf(event to spec.binding)
        }
        val bindings = atoms.map { it.second }
        val common = bindings.distinct().singleOrNull()
        require(common != null || TriggerBinding.ATTACHED !in bindings) {
            "Attachment triggers must share the same binding"
        }
        return TriggerSpec(
            event = AnyOf(atoms.map { it.first }, if (common == null) bindings else emptyList()),
            binding = common ?: TriggerBinding.ANY
        )
    }
}

/**
 * An object as the subject of a trigger — see [Triggers.self], [Triggers.attached], [Triggers.a],
 * [Triggers.another]. Its verbs describe what happens *to* or is done *by* that object.
 */
class ObjectTriggerSubject internal constructor(
    private val filter: GameObjectFilter?,
    private val binding: TriggerBinding,
) {
    private val filterOrAny: GameObjectFilter get() = filter ?: GameObjectFilter.Any

    private fun spec(event: EventPattern) = TriggerSpec(event = event, binding = binding)

    private fun unfiltered(verb: String) {
        require(filter == null) { "Triggers.<subject>.$verb() can't carry a subject filter — its event has no filter axis" }
    }

    private fun only(verb: String, vararg allowed: TriggerBinding) {
        require(binding in allowed) { "Triggers.<subject>.$verb() supports ${allowed.joinToString()} subjects, not $binding" }
    }

    /**
     * Narrows [Triggers.self] or [Triggers.attached] by a characteristic the object must have when
     * the event happens ("when this creature, if it's a Spider, …"). The filtered subjects [Triggers.a]
     * and [Triggers.another] take their filter directly.
     */
    fun matching(filter: GameObjectFilter): ObjectTriggerSubject {
        require(this.filter == null) { "Triggers.<subject>.matching() narrows an unfiltered subject; pass the filter to a()/another() instead" }
        return ObjectTriggerSubject(filter, binding)
    }

    // ---- Zone changes ------------------------------------------------------------------------

    /** "enters" (the battlefield). [from] restricts the zone it came from — "enters from exile". */
    fun enters(from: Zone? = null, excludeFrom: Set<Zone> = emptySet()): TriggerSpec {
        require(from == null || excludeFrom.isEmpty()) { "use either from or excludeFrom" }
        return spec(ZoneChangeEvent(filter = filterOrAny, from = from, to = Zone.BATTLEFIELD, excludeFrom = excludeFrom))
    }

    /**
     * "enters attacking" — the subject is put onto the battlefield attacking (CR 508.4), e.g. a
     * token created "tapped and attacking" or a card put from hand "tapped and attacking" (Arni
     * Metalbrow). A creature that enters attacking was never declared as an attacker, so this never
     * overlaps [attacks]; "attacks or enters attacking" is `Triggers.or(subject.attacks(),
     * subject.entersAttacking())`.
     */
    fun entersAttacking(): TriggerSpec =
        spec(ZoneChangeEvent(filter = filterOrAny.attacking(), to = Zone.BATTLEFIELD))

    /**
     * "Whenever a permanent you control **enters tapped**" (Amulet of Vigor): the enters trigger with
     * `.tapped()` folded into the filter. Matched by how the permanent *entered* — put onto the
     * battlefield tapped, a tapland, a token created tapped — so one that enters untapped and is
     * tapped afterwards never matches, and one that entered tapped still does after being untapped
     * in the same resolution.
     */
    fun entersTapped(): TriggerSpec =
        spec(ZoneChangeEvent(filter = filterOrAny.tapped(), to = Zone.BATTLEFIELD))

    /**
     * "leaves the battlefield", to [to] (any zone when null), or anywhere but [excludeTo] ("leaves
     * without dying" is `excludeTo = Zone.GRAVEYARD`). [excludeSacrifice] skips a leave caused by a
     * sacrifice. [asCraftMaterial] is "is exiled from the battlefield while you're activating a craft
     * ability" (CR 702.167, Market Gnome) — only a Craft-cost exile, never a removal-style one.
     *
     * "Dies" (to a graveyard) is [dies].
     */
    fun leaves(
        to: Zone? = null,
        excludeTo: Zone? = null,
        excludeSacrifice: Boolean = false,
        asCraftMaterial: Boolean = false,
        asEmergeSacrifice: Boolean = false,
        destroyedByOpponent: Boolean = false,
        sacrificedOrDestroyed: Boolean = false,
    ): TriggerSpec {
        require(to != Zone.GRAVEYARD || excludeTo != null || excludeSacrifice || sacrificedOrDestroyed || asCraftMaterial || asEmergeSacrifice) {
            "leaves(to = Zone.GRAVEYARD) is dies()"
        }
        return spec(
            ZoneChangeEvent(
                filter = filterOrAny,
                from = Zone.BATTLEFIELD,
                to = to,
                excludeTo = excludeTo,
                excludeSacrifice = excludeSacrifice,
                requireCraftMaterial = asCraftMaterial,
                requireEmergeSacrifice = asEmergeSacrifice,
                destroyedByOpponent = destroyedByOpponent,
                sacrificedOrDestroyed = sacrificedOrDestroyed,
            )
        )
    }

    /**
     * "dies" — put into a graveyard from the battlefield (CR 700.4). Also the wording for a
     * noncreature permanent "put into a graveyard from the battlefield": same event.
     */
    fun dies(recordedAs: String? = null, movedByOpponentEffect: Boolean = false): TriggerSpec =
        spec(ZoneChangeEvent(
            filter = filterOrAny, from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD,
            recordedAs = recordedAs, movedByOpponentEffect = movedByOpponentEffect
        ))

    /**
     * A zone change that doesn't touch the battlefield — "is put into a graveyard from anywhere"
     * (`changesZone(to = Zone.GRAVEYARD)`), "is put into your hand from your library". Battlefield
     * moves are [enters] / [leaves] / [dies].
     */
    fun changesZone(
        from: Zone? = null,
        to: Zone? = null,
        excludeTo: Zone? = null,
        excludeFrom: Zone? = null,
    ): TriggerSpec {
        require(excludeFrom == null || from == null) { "use either from or excludeFrom" }
        require(from != Zone.BATTLEFIELD && to != Zone.BATTLEFIELD) {
            "a battlefield zone change is enters()/leaves()/dies()"
        }
        require(from != null || to != null) { "changesZone() needs a from or a to zone" }
        return spec(ZoneChangeEvent(filter = filterOrAny, from = from, to = to, excludeTo = excludeTo, excludeFrom = setOfNotNull(excludeFrom)))
    }

    // ---- Combat ------------------------------------------------------------------------------

    /**
     * "attacks". [requires] is a conjunctive set of [AttackPredicate]s — "attacks alone"
     * (`AttackPredicate.Alone`), "attacks a player" (`DefenderIsPlayer`, which never fires on a
     * planeswalker or battle, CR 508.1), "attacks a player alone" (`AloneAgainstPlayer`,
     * CR 506.6), "attacks for the first time each turn"
     * (`FirstTimeEachTurn`), battalion (`AttackerCountAtLeast(3)`), pack tactics
     * (`AttackersTotalPowerAtLeast(6)`).
     */
    fun attacks(requires: Set<AttackPredicate> = emptySet()): TriggerSpec =
        spec(AttackEvent(filter = filter, requires = requires))

    /**
     * "blocks". [attackerFilter] constrains the blocked attacker ("blocks a creature with flying");
     * [minBlockedAttackers] is "blocks two or more creatures" (Lairwatch Giant), a single trigger
     * per combat, [Triggers.self]-only. With [attackerFilter] the trigger fires once **per matching
     * blocked attacker**, with that attacker as the triggering entity ("that creature") — under
     * [Triggers.self] (Skystinger) or [Triggers.attached] ("whenever equipped creature blocks a
     * creature, that creature doesn't untap…", Shield of the Righteous; pass
     * `GameObjectFilter.Creature` for "a creature"). Under [Triggers.a] the triggering entity is
     * the blocker, once for each matching attacker it blocks.
     */
    fun blocks(attackerFilter: GameObjectFilter? = null, minBlockedAttackers: Int = 1): TriggerSpec {
        require(attackerFilter == null || binding != TriggerBinding.OTHER) {
            "attackerFilter is supported with SELF, ATTACHED or ANY binding"
        }
        require(minBlockedAttackers >= 1) { "minBlockedAttackers must be at least 1" }
        require(minBlockedAttackers == 1 || binding == TriggerBinding.SELF) {
            "minBlockedAttackers is only supported with TriggerBinding.SELF"
        }
        require(minBlockedAttackers == 1 || attackerFilter == null) {
            "minBlockedAttackers counts every blocked attacker, so it can't be combined with attackerFilter"
        }
        return spec(BlockEvent(filter = filter, attackerFilter = attackerFilter, minBlockedAttackers = minBlockedAttackers))
    }

    /**
     * "becomes blocked [by a creature matching [by]]". Under [Triggers.self] the bare form fires
     * **once** however many creatures block, with the source as the triggering entity;
     * `by` fires once **per matching blocker**, with that blocker as the triggering entity
     * (Sylvan Basilisk, "destroy that creature"). `by` also supports [Triggers.attached]. A
     * filtered SELF/ATTACHED subject is rejected: the event's filter axis is the blocker.
     * [oncePerCombat] (with `by`) is the "becomes blocked by **one or more** [filter] creatures"
     * wording: one trigger however many matching creatures block, with the blocked creature as the
     * triggering entity (Hedron Blade).
     * Under [Triggers.a] the subject filter is the blocked creature ("whenever a Beast becomes blocked").
     */
    fun becomesBlocked(by: GameObjectFilter? = null, oncePerCombat: Boolean = false): TriggerSpec {
        if (binding == TriggerBinding.SELF || binding == TriggerBinding.ATTACHED) {
            unfiltered("becomesBlocked")
            require(!oncePerCombat || by != null) { "becomesBlocked(oncePerCombat) needs a blocker filter `by`" }
            return spec(BecomesBlockedEvent(filter = by, oncePerCombat = oncePerCombat))
        }
        require(by == null && !oncePerCombat) { "becomesBlocked(by, oncePerCombat) requires Triggers.self or Triggers.attached" }
        return spec(BecomesBlockedEvent(filter = filter))
    }

    /** “Whenever one or more [filter] creatures become blocked” (Hezrou). Group the matching
     * attackers, independently of the number or characteristics of their blockers. */
    fun oneOrMoreBecomeBlocked(): TriggerSpec {
        require(binding == TriggerBinding.ANY) { "oneOrMoreBecomeBlocked requires Triggers.a" }
        return spec(BecomesBlockedEvent(filter = filter, oncePerCombat = true))
    }

    /**
     * "blocks or becomes blocked [by a creature matching [by]]" — the combat partner is the
     * triggering entity. The partner-less wording (Spitting Slug) and "by **one or more** Orcs"
     * (Dwarven Soldier) are a single trigger per combat; "by **a** creature" (Corrosive Ooze) fires
     * once per matching partner, which is why [oncePerCombat] defaults on only without [by].
     */
    fun blocksOrBecomesBlocked(by: GameObjectFilter? = null, oncePerCombat: Boolean = by == null): TriggerSpec {
        if (binding == TriggerBinding.ANY && filter != null) {
            require(by != null && !oncePerCombat) { "A global pair trigger requires a partner and fires per pair" }
            return spec(BlocksOrBecomesBlockedByEvent(partnerFilter = by, subjectFilter = filter))
        }
        unfiltered("blocksOrBecomesBlocked")
        return spec(BlocksOrBecomesBlockedByEvent(partnerFilter = by, oncePerCombat = oncePerCombat))
    }

    /**
     * "attacks and isn't blocked" — fires as declare blockers ends with no blocker assigned (CR 509.3g).
     * Under [Triggers.a] / [Triggers.another] the subject filter picks the unblocked attacker
     * ("whenever a Rogue you control attacks and isn't blocked"), which becomes the triggering entity.
     */
    fun attacksAndIsntBlocked(): TriggerSpec {
        if (binding == TriggerBinding.SELF || binding == TriggerBinding.ATTACHED) {
            unfiltered("attacksAndIsntBlocked")
            return spec(BecomesUnblockedEvent())
        }
        return spec(BecomesUnblockedEvent(filter = filter))
    }

    // ---- Damage ------------------------------------------------------------------------------

    /**
     * "deals damage [to [to]]". [batch] is the "one or more" template (CR 603.2c): on an observer
     * ([TriggerBinding.ANY]) "one or more … are dealt damage", on [self] "this deals damage to one
     * or more creatures" (Briarbridge Patrol) — once per batch, not per recipient; [requireExcess]
     * is "excess damage". Combat damage is [dealsCombatDamage].
     */
    fun dealsDamage(
        to: Recipient = Recipient.Any,
        damageType: DamageType = DamageType.Any,
        requireExcess: Boolean = false,
        batch: Boolean = false,
        requires: Set<DamagePredicate> = emptySet(),
        exactly: Int? = null,
        perSource: Boolean = false,
    ): TriggerSpec = spec(
        DealsDamageEvent(
            perSource = perSource,
            exactAmount = exactly,
            damageType = damageType,
            recipient = to,
            sourceFilter = filter,
            requires = requires,
            requireExcess = requireExcess,
            batch = batch || perSource,
        )
    )

    /** "deals combat damage [to [to]]" — [dealsDamage] with [DamageType.Combat]. */
    fun dealsCombatDamage(
        to: Recipient = Recipient.Any,
        requireExcess: Boolean = false,
        batch: Boolean = false,
        requires: Set<DamagePredicate> = emptySet(),
    ): TriggerSpec = dealsDamage(to, DamageType.Combat, requireExcess, batch, requires)

    /**
     * "is dealt damage" — or, with [by], "a source matching [by] deals damage to <subject>".
     * Without [by], simultaneous damage to the subject is one event (CR 603.2c): it triggers once
     * and "that much" is the total (Fungusaur, Boros Reckoner, Pain for All). With [by] it
     * triggers once per damage source, which becomes the triggering entity — "whenever a source
     * deals damage to this creature" is `by = GameObjectFilter.Any` (Nested Ghoul, Phyrexian
     * Obliterator). Under [Triggers.a] / [Triggers.another] the subject filter picks the damaged
     * permanent, which becomes the triggering entity ("whenever a creature an opponent controls
     * with a bounty counter on it is dealt damage, destroy it"); that observer form takes no [by].
     * [damageType] keeps only combat or noncombat damage — "whenever this is dealt combat damage"
     * (Wall of Essence) is `isDealtDamage(damageType = DamageType.Combat)`.
     */
    fun isDealtDamage(by: GameObjectFilter? = null, damageType: DamageType = DamageType.Any): TriggerSpec {
        if (binding == TriggerBinding.ANY || binding == TriggerBinding.OTHER) {
            require(by == null) {
                "Triggers.a/another(…).isDealtDamage() can't filter the damage source"
            }
            return spec(DamageReceivedEvent(recipient = filterOrAny, damageType = damageType))
        }
        unfiltered("isDealtDamage")
        require(by == null || binding == TriggerBinding.SELF) {
            "Triggers.attached.isDealtDamage() can't filter the damage source"
        }
        return spec(DamageReceivedEvent(source = by, damageType = damageType))
    }

    /**
     * "a creature [matching [dying]] dealt damage by <subject> this turn dies" (Soul Collector,
     * Trophy Hunter). [dying] is matched against the dead creature's last-known information
     * (CR 608.2h). Under [Triggers.attached] the damage is read off the attachment target when the
     * creature dies, so the Equipment can move in between (Scythe of the Wretched). Under
     * [Triggers.a] the subject filter is the damaging source, matched by last-known information from
     * when it dealt the damage (Shelob, "by a Spider you controlled").
     */
    fun damagedCreatureDies(dying: GameObjectFilter? = null): TriggerSpec =
        spec(CreatureDealtDamageBySourceDiesEvent(sourceFilter = filter, dyingFilter = dying))

    // ---- Tap / untap / face / transform ------------------------------------------------------

    /**
     * "becomes tapped". [reason] restricts why ([TapReason.TEAMWORK] — "to pay a teamwork cost",
     * CR 702.194a); [firstTimeEachTurn] is per *permanent* ("if it's the first time that creature has
     * become tapped this turn"), not per ability — that is `oncePerTurn`. The "one or more … become
     * tapped" batch is [BatchTriggerSubject.becomeTapped]. [exceptReason] excludes one cause
     * ([TapReason.ATTACK] — "if it isn't being declared as an attacker", Verity Circle).
     */
    fun becomesTapped(
        reason: TapReason? = null,
        firstTimeEachTurn: Boolean = false,
        exceptReason: TapReason? = null,
    ): TriggerSpec =
        spec(TapEvent(filter = filter, reason = reason, firstTimeEachTurn = firstTimeEachTurn, exceptReason = exceptReason))

    /** "becomes untapped". */
    fun becomesUntapped(): TriggerSpec = spec(UntapEvent(filter = filter))

    /**
     * "Whenever you tap this land / creature for mana" — a *non-mana* rider on the permanent's own
     * {T} mana ability (Forbidden Orchard, Zhur-Taa Druid). Under [Triggers.self] it names no
     * permanent type: the source is the permanent, whatever it is. It fires however the permanent
     * was tapped to pay (manual activation or auto-pay) and goes on the stack, so it may target.
     * A rider that *adds* mana is a triggered mana ability (CR 605.1b) — author that as
     * `AdditionalManaOnSourceTap`.
     *
     * Under [Triggers.attached] it is "Whenever enchanted / fortified land is tapped for mana"
     * (C.A.M.P.) — by *any* player, since the passive voice names no tapper. The resolving effect
     * reads the colors of the mana the land produced through
     * `GameObjectFilter.sharingColorWithTriggeringMana()`.
     */
    fun tappedForMana(): TriggerSpec {
        // The subject supplies the permanent filter for "whenever a land is tapped for mana".
        if (binding == TriggerBinding.ANY) {
            return spec(PermanentTappedForMana(player = Player.Each, permanentFilter = filter))
        }
        only("tappedForMana", TriggerBinding.SELF, TriggerBinding.ATTACHED)
        unfiltered("tappedForMana")
        // ATTACHED is "enchanted / fortified land"; SELF is this permanent, land or not.
        return if (binding == TriggerBinding.ATTACHED) {
            spec(PermanentTappedForMana(player = Player.Each, permanentFilter = GameObjectFilter.Land))
        } else {
            spec(PermanentTappedForMana(player = Player.You, permanentFilter = null))
        }
    }

    /**
     * "a mana ability of this permanent resolves" — any mana ability, {T} or not, manual or
     * auto-paid. `DynamicAmounts.triggerManaProduced()` is the amount of mana it produced.
     */
    fun manaAbilityResolves(): TriggerSpec {
        only("manaAbilityResolves", TriggerBinding.SELF)
        unfiltered("manaAbilityResolves")
        return spec(EventPattern.ManaAbilityResolved)
    }

    /** The triggering entity is the creature mentored by the current attachment's host. */
    fun mentors(): TriggerSpec {
        only("mentors", TriggerBinding.ATTACHED)
        unfiltered("mentors")
        return spec(EventPattern.Mentored)
    }

    /**
     * "is turned face up" — this, the attached, or (under an unfiltered [Triggers.a]) any permanent
     * (Aphetto Runecaster). "Whenever a [filter] you control is turned face up", matched on its
     * face-up characteristics, is [PlayerTriggerSubject.permanentTurnedFaceUp].
     */
    fun turnedFaceUp(): TriggerSpec {
        unfiltered("turnedFaceUp")
        return spec(TurnFaceUpEvent)
    }

    /**
     * "Whenever this creature mutates" (CR 702.140d) — a mutating creature spell merged with this
     * permanent, whether it went over or under, and whether this card is the mutating one or an
     * existing component. Under [Triggers.a] / [Triggers.another] the subject filter picks the
     * merged permanent, which becomes the triggering entity: `Triggers.a(Creature.youControl())
     * .mutates()` is "whenever a creature you control mutates" (Essence Symbiote).
     */
    fun mutates(): TriggerSpec {
        only("mutates", TriggerBinding.SELF, TriggerBinding.ANY, TriggerBinding.OTHER)
        if (binding == TriggerBinding.SELF) unfiltered("mutates")
        return spec(MutateEvent(filter = filterOrAny))
    }

    /**
     * "transforms" — [intoBackFace] `true` to the back face, `false` to the front, `null` either way.
     * Under [Triggers.a] / [Triggers.another] the subject's filter is matched against the permanent's
     * post-transform characteristics: `Triggers.a(Permanent.youControl().withSubtype("Phyrexian"))
     * .transforms()` is "whenever a permanent you control transforms into a Phyrexian".
     */
    fun transforms(intoBackFace: Boolean? = null): TriggerSpec =
        spec(TransformEvent(intoBackFace = intoBackFace, filter = filter ?: GameObjectFilter.Any))

    /** "phases in" (CR 702.26). */
    fun phasesIn(): TriggerSpec = spec(PhasesInEvent(filter = filter))

    /** "Whenever this permanent phases out" (Teferi's Imp). */
    fun phasesOut(): TriggerSpec {
        require(binding == TriggerBinding.SELF)
        return spec(PhasesOutEvent)
    }

    // ---- Targeting ---------------------------------------------------------------------------

    /**
     * "becomes the target of a spell or ability". [of] narrows the *targeting* object ("an Aura
     * spell" — Brine Comber). [byYou] / [byOpponent] are "you control" / "an opponent controls";
     * [spellsOnly] / [abilitiesOnly] drop the other half. [firstTimeEachTurn] with [byYou] is
     * valiant (the first time *you* target it); alone it is the first time anything targets it
     * (Angelic Cub). [includeSpellTargets] also fires when a matching *spell* on the stack is targeted
     * (Surrak, Elusive Hunter); [players] widens to the targeted players it names — `Player.Any` for
     * "a player or permanent" (Loki, God of Mischief), `Player.You` for "you or another permanent you
     * control" (Valkmira, Protector's Shield); the subject's filter still narrows the object half. [ofBackupAbility] is "the target of a backup
     * ability" (Mirror-Shield Hoplite). [targetsOnlyIt] is "… that targets only it" — every target
     * of the spell or ability is this object (Agrus Kos, Eternal Soldier). [batch] is the "one or
     * more … become the target" template — once per targeting spell or ability, however many of
     * its targets match (Leyline of Combustion); see [BecomesTargetEvent.batch].
     */
    fun becomesTarget(
        of: GameObjectFilter? = null,
        byYou: Boolean = false,
        byOpponent: Boolean = false,
        spellsOnly: Boolean = false,
        abilitiesOnly: Boolean = false,
        activatedOnly: Boolean = false,
        firstTimeEachTurn: Boolean = false,
        includeSpellTargets: Boolean = false,
        players: Player? = null,
        ofBackupAbility: Boolean = false,
        targetsOnlyIt: Boolean = false,
        batch: Boolean = false,
    ): TriggerSpec = spec(
        BecomesTargetEvent(
            targetFilter = filterOrAny,
            byYou = byYou,
            byOpponent = byOpponent,
            firstTimeEachTurn = firstTimeEachTurn,
            includeSpellTargets = includeSpellTargets,
            spellsOnly = spellsOnly,
            playerTargets = players,
            abilitiesOnly = abilitiesOnly || activatedOnly,
            activatedOnly = activatedOnly,
            sourceFilter = of,
            backupAbilitiesOnly = ofBackupAbility,
            targetsOnlyIt = targetsOnlyIt,
            batch = batch,
        )
    )

    // ---- Counters ----------------------------------------------------------------------------

    /**
     * "one or more [type] counters are put on" it ([type] null = any kind). [by] is "you put"
     * ([Player.You]); [firstTimeEachTurn] is "for the first time this turn" (Stalwart Successor);
     * [batch] is the "on one or more <permanents>" template (CR 603.2c) — see
     * [CountersPlacedEvent.batch]; [orPlayer] widens the recipient to "a permanent **or player**"
     * (All Will Be One) — see [CountersPlacedEvent.includePlayers]; [perCounter] is "whenever **a**
     * [type] counter is put on" — once per counter (Flourishing Defenses), see
     * [CountersPlacedEvent.perCounter]; [nth] is "when the **twelfth** [type] counter is put on" —
     * the placement that reaches that count (Midnight Clock), see [CountersPlacedEvent.nth].
     */
    fun getsCounters(
        type: CounterType? = null,
        by: Player? = null,
        firstTimeEachTurn: Boolean = false,
        batch: Boolean = false,
        orPlayer: Boolean = false,
        perCounter: Boolean = false,
        nth: Int? = null,
    ): TriggerSpec = spec(
        CountersPlacedEvent(
            counterType = type,
            filter = filterOrAny,
            firstTimeEachTurn = firstTimeEachTurn,
            placedBy = by,
            batch = batch,
            includePlayers = orPlayer,
            perCounter = perCounter,
            nth = nth,
        )
    )

    /**
     * "one or more [type] counters are removed from" it. [lastRemoved] is "when the last [type]
     * counter is removed" (CR 310.12b and the other countdown mechanics); [byDamagePrevention] is a
     * removal made to prevent damage; [by] is the player who must have removed them ("when **you**
     * remove the last intervention counter"); [perCounter] is "whenever **a** [type] counter is
     * removed" — once per counter (Protean Hydra), see [CountersRemovedEvent.perCounter].
     */
    fun losesCounters(
        type: CounterType? = null,
        lastRemoved: Boolean = false,
        byDamagePrevention: Boolean = false,
        by: Player? = null,
        perCounter: Boolean = false,
    ): TriggerSpec = spec(
        CountersRemovedEvent(
            counterType = type,
            filter = filterOrAny,
            lastRemoved = lastRemoved,
            byDamagePrevention = byDamagePrevention,
            removedBy = by,
            perCounter = perCounter,
        )
    )

    // ---- Keyword actions done by / to the object ---------------------------------------------

    /** "trains" (CR 702.149c) — only when a resolving training ability's counter actually lands. */
    fun trains(): TriggerSpec {
        unfiltered("trains")
        return spec(TrainedEvent)
    }

    /** "evolves" (CR 702.100b) — only when a resolving evolve ability's counter actually lands. */
    fun evolves(): TriggerSpec {
        unfiltered("evolves")
        return spec(EvolvedEvent)
    }

    /**
     * "a [quality] is championed with this creature" (CR 702.72) — the champion clause already
     * restricts what can be exiled, so the quality isn't restated.
     */
    fun champions(): TriggerSpec {
        unfiltered("champions")
        return spec(ChampionedEvent)
    }

    /** "Whenever this creature enlists a creature." */
    fun enlists(): TriggerSpec {
        unfiltered("enlists")
        only("enlists", TriggerBinding.SELF)
        return spec(EnlistedEvent)
    }

    /**
     * "When you do" after "you may exert this creature as it attacks" (CR 701.43d) — pair with the
     * [com.wingedsheep.sdk.scripting.ExertAsItAttacks] static it is linked to (CR 607.2h).
     */
    fun exertedAsItAttacks(): TriggerSpec {
        unfiltered("exertedAsItAttacks")
        only("exertedAsItAttacks", TriggerBinding.SELF)
        return spec(ExertedEvent(asItAttacks = true))
    }

    /** "crews a Vehicle" — the Vehicle is `EffectTarget.TriggeringEntity`. */
    fun crews(): TriggerSpec {
        unfiltered("crews")
        return spec(CrewsEvent)
    }

    /** "saddles a Mount". */
    fun saddles(): TriggerSpec {
        unfiltered("saddles")
        return spec(SaddlesEvent)
    }

    /** "becomes saddled [for the first time each turn]" (CR 702.171b). */
    fun becomesSaddled(firstTimeEachTurn: Boolean = false): TriggerSpec =
        spec(BecameSaddledEvent(filter = filterOrAny, firstTimeEachTurn = firstTimeEachTurn))

    /** "becomes crewed [for the first time each turn]" — a crew ability of it resolved (CR 702.122e). */
    fun becomesCrewed(firstTimeEachTurn: Boolean = false): TriggerSpec =
        spec(BecameCrewedEvent(filter = filterOrAny, firstTimeEachTurn = firstTimeEachTurn))

    /** "becomes renowned" (CR 702.112b). */
    fun becomesRenowned(): TriggerSpec = spec(BecameRenownedEvent(filter = filterOrAny))

    /**
     * "'s [keyword] cost is paid" — `Triggers.self.keywordCostPaid(Keyword.ECHO)` is "when this
     * creature's echo cost is paid" (Shah of Naar Isle). [by] is the player who must have paid:
     * `Triggers.self.keywordCostPaid(Keyword.CUMULATIVE_UPKEEP, by = Player.You)` is "whenever you
     * pay this enchantment's cumulative upkeep" (Hibernation's End).
     */
    fun keywordCostPaid(keyword: Keyword, by: Player? = null): TriggerSpec =
        spec(KeywordCostPaidEvent(keyword = keyword, filter = filterOrAny, paidBy = by))

    /** "becomes monstrous" (CR 701.37b). */
    fun becomesMonstrous(): TriggerSpec = spec(BecameMonstrousEvent(filter = filterOrAny))

    /** "becomes plotted" (CR 718) — fires for the plotted card itself, face up in exile. */
    fun becomesPlotted(): TriggerSpec {
        unfiltered("becomesPlotted")
        only("becomesPlotted", TriggerBinding.SELF)
        return spec(BecomesPlottedEvent)
    }

    /** "explores" (CR 701.44), optionally gated on the revealed card ([ExploreReveal.LAND] / `NONLAND`). */
    fun explores(revealed: ExploreReveal = ExploreReveal.ANY): TriggerSpec =
        spec(ExploredEvent(filter = filter, revealedType = revealed))

    /** "connives" (CR 701.50) — a real connive only, not the Teo looting shape. */
    fun connives(): TriggerSpec = spec(ConnivedEvent(filter = filter))

    /** "fights" (CR 701.14) — once per creature that fights; the fighter is the triggering entity. */
    fun fights(batch: Boolean = false): TriggerSpec = spec(FoughtEvent(filter = filterOrAny, batch = batch))

    /**
     * The subject (an Aura or Equipment) "becomes attached to" a permanent matching [to] (CR 603.2f).
     * [controller] is who must control the attachment ("an Aura you control"). The host is
     * `EffectTarget.AttachedToTriggeringPermanent`.
     */
    fun becomesAttached(to: GameObjectFilter = GameObjectFilter.Any, controller: Player = Player.Any): TriggerSpec = spec(
        BecomesAttachedEvent(attachmentFilter = filterOrAny, attachmentController = controller, attachedToFilter = to)
    )

    /**
     * The subject "becomes unattached from" a permanent matching [from] (CR 701.3d) — every
     * unattach path, including either side leaving and the SBA unattach.
     */
    fun becomesUnattached(from: GameObjectFilter = GameObjectFilter.Any, controller: Player = Player.Any): TriggerSpec = spec(
        BecomesUnattachedEvent(attachmentFilter = filterOrAny, attachmentController = controller, unattachedFromFilter = from)
    )

    /**
     * Control of the object changes. [ControlChangeDirection.GAINED] on [Triggers.self] is "when you
     * gain control of this"; `LOST` is "when you lose control of" it (Stolen Uniform's watched
     * permanent). [toOpponent] with `LOST` under [Triggers.a] is "whenever an opponent gains control
     * of a permanent from you" — owned by the *old* controller via look-back-in-time (CR 603.10).
     */
    fun controlChanges(direction: ControlChangeDirection, toOpponent: Boolean = false): TriggerSpec {
        unfiltered("controlChanges")
        return spec(ControlChangeEvent(direction, requireOpponent = toOpponent))
    }

    // ---- Things that happen to a card rather than a permanent --------------------------------

    /** "when you cast this spell" — a cast trigger, on the stack (pair with `interveningIf`, CR 603.4). */
    fun isCast(): TriggerSpec {
        unfiltered("isCast")
        only("isCast", TriggerBinding.SELF)
        return spec(CastThisSpellEvent)
    }

    /** "when you cycle this card". */
    fun isCycled(): TriggerSpec {
        unfiltered("isCycled")
        only("isCycled", TriggerBinding.SELF)
        return spec(CycleEvent(Player.You))
    }

    /**
     * "when you discard this card" — fires as it's discarded, wherever the discard sends it (madness).
     * [cause] narrows it to "when a spell or ability an opponent controls causes you to discard this
     * card" ([ZoneChangeCause.DiscardedByOpponentEffect], Psychic Purge); that controller is
     * [Player.ControllerOfCause].
     */
    fun isDiscarded(cause: ZoneChangeCause = ZoneChangeCause.Any): TriggerSpec {
        unfiltered("isDiscarded")
        only("isDiscarded", TriggerBinding.SELF)
        return spec(DiscardEvent(player = Player.You, cause = cause))
    }

    /** "when you sacrifice this" — only a sacrifice; [dies] also fires on destruction. */
    fun isSacrificed(): TriggerSpec {
        unfiltered("isSacrificed")
        only("isSacrificed", TriggerBinding.SELF)
        return spec(PermanentsSacrificedEvent())
    }

    /**
     * "when you unlock this door" (CR 709.5h) — authored on a Room face; fires only for the face that
     * owns it, whether unlocked by being cast or by the unlock special action.
     */
    fun doorUnlocked(): TriggerSpec {
        unfiltered("doorUnlocked")
        only("doorUnlocked", TriggerBinding.SELF)
        return spec(DoorUnlockedEvent(Player.You))
    }

    /**
     * "at the beginning of the [step] of enchanted creature's controller" (Lingering Death,
     * Wanderlust) — the step belongs to the attached permanent's controller, but the ability is
     * still the Aura's: the Aura's controller controls it. "That player" is bound as the triggering
     * player — reach them with `Player.TriggeringPlayer`, not `EffectTarget.Controller`. For an
     * ability the Aura *grants* ("enchanted creature has 'at the beginning of your upkeep …'"),
     * use `GrantTriggeredAbility` with `Triggers.you.beginningOf(step)` (Custody Battle).
     */
    fun beginningOf(step: Step): TriggerSpec {
        unfiltered("beginningOf")
        only("beginningOf", TriggerBinding.ATTACHED)
        return spec(StepEvent(step, Player.You))
    }

    /**
     * "whenever [by] activates an ability of <subject> [with|without {T} in its activation cost]"
     * — the attached form of [PlayerTriggerSubject.activatesAbility]. [tapInCost] and
     * [includeManaAbilities] read as there: Artifact Possession's "without {T}" counts mana
     * abilities (`WITHOUT` + `includeManaAbilities`), Imprison's "with {T} … that isn't a mana
     * ability" is `WITH` alone. The triggering entity is the activated ability on the stack ("counter
     * that ability"), or the permanent itself for a mana ability, which never uses the stack;
     * `ControllerOfTriggeringEntity` reads the permanent's controller through either.
     */
    fun hasAbilityActivated(
        by: Player = Player.Each,
        tapInCost: TapSymbolInCost? = null,
        includeManaAbilities: Boolean = false,
    ): TriggerSpec {
        unfiltered("hasAbilityActivated")
        only("hasAbilityActivated", TriggerBinding.ATTACHED)
        return spec(
            AbilityActivatedEvent(player = by, tapInCost = tapInCost, includeManaAbilities = includeManaAbilities)
        )
    }
}

/**
 * "one or more [filter] …" as the subject — batching triggers (CR 603.2c) that fire once per
 * simultaneous batch however many objects are in it. See [Triggers.oneOrMore] /
 * [Triggers.oneOrMoreOther].
 *
 * For [enter] and [die], a filter with no controller predicate means "you control" — say it with
 * `.youControl()` anyway; `.opponentControls()` / `.anyController()` widen it.
 */
class BatchTriggerSubject internal constructor(
    private val filter: GameObjectFilter,
    private val excludeSource: Boolean,
) {
    private fun spec(event: EventPattern) = TriggerSpec(event = event, binding = TriggerBinding.ANY)

    /** One trigger for a group of permanents phasing out simultaneously. */
    fun phaseOut(): TriggerSpec {
        require(filter == GameObjectFilter.Permanent)
        return TriggerSpec(PhasesOutEvent, if (excludeSource) TriggerBinding.OTHER else TriggerBinding.ANY)
    }

    private fun noOther(verb: String) {
        require(!excludeSource) { "Triggers.oneOrMoreOther(…).$verb() isn't supported — its event has no source exclusion" }
    }

    /** "enter" (the battlefield). The matching members are the payoff's captured collection. */
    fun enter(excludePlayedLands: Boolean = false): TriggerSpec = spec(PermanentsEnteredEvent(
        filter = filter, excludeSource = excludeSource, excludePlayedLands = excludePlayedLands
    ))

    /**
     * "die" — once per death batch, so a board wipe fires it once. The filter picks the types:
     * with a noncreature filter it reads "are put into a graveyard from the battlefield"
     * (`oneOrMore(GameObjectFilter.CreatureOrArtifact.youControl()).die()`, Seer of Stolen Sight).
     */
    fun die(): TriggerSpec = spec(CreaturesYouControlDiedEvent(filter = filter, excludeSelf = excludeSource))

    /** One departure trigger per batch, including cards destroyed or sacrificed together. */
    fun leave(): TriggerSpec =
        spec(LeaveBattlefieldWithoutDyingEvent(filter = filter, excludeSelf = excludeSource, includeDeaths = true))

    /** "leave the battlefield without dying" — to any zone but a graveyard. */
    fun leaveWithoutDying(): TriggerSpec =
        spec(LeaveBattlefieldWithoutDyingEvent(filter = filter, excludeSelf = excludeSource))

    /**
     * "block" — once per block declaration however many matching creatures block, and not at all
     * when none does (Tide of War: `oneOrMore(GameObjectFilter.Creature).block()`). The filter
     * reads the blockers with no implicit controller.
     */
    fun block(): TriggerSpec {
        noOther("block")
        return spec(BlockEvent(filter = filter, batch = true))
    }

    /**
     * "deal combat damage to a player" — once per player hit, bound as `Player.TriggeringPlayer`;
     * the damage the matching creatures dealt that player is `DynamicAmounts.triggerDamageAmount()`
     * ("that damage", Broodcaller Scourge).
     */
    fun dealCombatDamageToAPlayer(): TriggerSpec {
        noOther("dealCombatDamageToAPlayer")
        return spec(OneOrMoreDealCombatDamageToPlayerEvent(sourceFilter = filter))
    }

    /**
     * "deal combat damage to a player or battle" — once per player or battle hit; the matching
     * creatures that hit it are the captured collection (Zurgo and Ojutai).
     */
    fun dealCombatDamageToAPlayerOrBattle(): TriggerSpec {
        noOther("dealCombatDamageToAPlayerOrBattle")
        return spec(OneOrMoreDealCombatDamageToPlayerEvent(sourceFilter = filter, orBattle = true))
    }

    /**
     * "deal combat damage to an opponent" — [dealCombatDamageToAPlayer] counting only your
     * opponents; once per opponent hit, bound as `Player.TriggeringPlayer` (Parapet Thrasher).
     */
    fun dealCombatDamageToAnOpponent(anyController: Boolean = false): TriggerSpec {
        noOther("dealCombatDamageToAnOpponent")
        return spec(OneOrMoreDealCombatDamageToPlayerEvent(
            sourceFilter = filter, toOpponents = true, anyController = anyController
        ))
    }

    /**
     * "deal combat damage to one or more players" — once per combat-damage batch however many
     * players were hit; every matching creature that hit one is the captured collection. No
     * triggering player is bound (Contaminant Grafter); the players hit are
     * `DynamicAmounts.playersDealtDamageThisWay()` / `Player.InCollection(IterationSpace.TRIGGER_DAMAGED_PLAYERS)`.
     */
    fun dealCombatDamageToOneOrMorePlayers(): TriggerSpec {
        noOther("dealCombatDamageToOneOrMorePlayers")
        return spec(OneOrMoreDealCombatDamageToPlayerEvent(sourceFilter = filter, toOneOrMorePlayers = true))
    }

    /**
     * "deal combat damage to one or more of your opponents" — [dealCombatDamageToOneOrMorePlayers]
     * counting only your opponents (Hordewing Skaab: draw "equal to the number of opponents dealt
     * damage this way" = `DynamicAmounts.playersDealtDamageThisWay()`).
     */
    fun dealCombatDamageToOneOrMoreOpponents(anyController: Boolean = false): TriggerSpec {
        noOther("dealCombatDamageToOneOrMoreOpponents")
        return spec(
            OneOrMoreDealCombatDamageToPlayerEvent(sourceFilter = filter, toOneOrMorePlayers = true, toOpponents = true, anyController = anyController)
        )
    }

    /**
     * "deal combat damage to you" — defensive; fires once per combat-damage batch.
     *
     * [perSourceController] fires once per player controlling matching creatures that hit you,
     * binding that player as `Player.TriggeringPlayer` — "whenever one or more creatures an
     * opponent controls deal combat damage to you, that opponent …" (Norn's Decree).
     *
     * [orPlaneswalkersYouControl] — "… to you or a planeswalker you control": one firing for you
     * and one for each planeswalker you control dealt combat damage (Vengeful Pharaoh).
     */
    fun dealCombatDamageToYou(
        perSourceController: Boolean = false,
        orPlaneswalkersYouControl: Boolean = false,
    ): TriggerSpec {
        noOther("dealCombatDamageToYou")
        return spec(
            OneOrMoreDealCombatDamageToYouEvent(
                sourceFilter = filter,
                perSourceController = perSourceController,
                orPlaneswalkersYouControl = orPlaneswalkersYouControl,
            )
        )
    }

    /**
     * "become tapped". A batch mixing causes is narrowed to the taps matching [reason], not
     * discarded. There is no first-time-each-turn rider: it's per-permanent and has no batch reading.
     */
    fun becomeTapped(reason: TapReason? = null, exceptReason: TapReason? = null): TriggerSpec {
        noOther("becomeTapped")
        return spec(TapEvent(filter = filter, batch = true, reason = reason, exceptReason = exceptReason))
    }

    /**
     * "you untap one or more … during your untap step" — the detector fires it only for the active
     * player's untap-step untaps, so no `triggerRestriction` is needed (The Millennium Calendar).
     */
    fun becomeUntapped(): TriggerSpec {
        noOther("becomeUntapped")
        return spec(UntapEvent(filter = filter, batch = true))
    }

    /**
     * "are put into your graveyard [from your library]" — from anywhere by default. The matching
     * cards are the captured collection (Hedge Shredder's "put them onto the battlefield").
     * [firstTimeEachTurn] is "… from anywhere for the first time each turn" (Crawling Sensation) —
     * only the batch holding the turn's first matching card, whether or not the source saw the earlier one.
     */
    fun putIntoYourGraveyard(fromLibrary: Boolean = false, firstTimeEachTurn: Boolean = false): TriggerSpec {
        noOther("putIntoYourGraveyard")
        require(!(fromLibrary && firstTimeEachTurn)) {
            "putIntoYourGraveyard: firstTimeEachTurn is only modelled for the from-anywhere trigger"
        }
        return spec(
            if (fromLibrary) CardsPutIntoGraveyardFromLibraryEvent(filter = filter)
            else CardsPutIntoGraveyardEvent(filter = filter, firstTimeEachTurn = firstTimeEachTurn)
        )
    }

    /**
     * "are put into graveyards from anywhere" — any player's graveyard, one trigger per batch
     * (Dennick, Pious Apparition). [CardsPutIntoGraveyardEvent] with `player = Player.Any`.
     */
    fun putIntoGraveyards(): TriggerSpec {
        noOther("putIntoGraveyards")
        return spec(CardsPutIntoGraveyardEvent(filter = filter, player = Player.Any))
    }

    /** Reordering cards within a library is not putting cards into it. */
    fun putIntoLibrary(): TriggerSpec {
        noOther("putIntoLibrary")
        return spec(ZoneChangeEvent(filter = filter.nontoken(), to = Zone.LIBRARY, excludeFrom = setOf(Zone.LIBRARY), batch = true))
    }

    /**
     * "leave your graveyard" — however they leave. Pair with `triggerRestriction =
     * Conditions.IsYourTurn` for "during your turn".
     */
    fun leaveYourGraveyard(): TriggerSpec {
        noOther("leaveYourGraveyard")
        return spec(CardsLeftYourGraveyardEvent(filter = filter))
    }

    /**
     * "are put into exile from [from]". Not scoped to one player's zones unless the filter says so
     * (Kaya, Spirits' Justice). [includeTokens] is the *permanents* wording — see
     * [CardsPutIntoExileEvent.includeTokens].
     */
    fun putIntoExile(
        from: Set<Zone> = setOf(Zone.GRAVEYARD, Zone.BATTLEFIELD),
        includeTokens: Boolean = false,
        fromYourZones: Set<Zone> = emptySet(),
        exiledByYourEffectFrom: Set<Zone> = emptySet(),
    ): TriggerSpec {
        noOther("putIntoExile")
        return spec(CardsPutIntoExileEvent(
            fromZones = from, filter = filter, includeTokens = includeTokens,
            fromYourZones = fromYourZones, exiledByYourEffectFrom = exiledByYourEffectFrom,
        ))
    }
}

/**
 * A player as the subject of a trigger — see [Triggers.you], [Triggers.anOpponent],
 * [Triggers.anyPlayer], [Triggers.chosenOpponent]. Inside the effect, the acting player is
 * `Player.TriggeringPlayer`.
 */
class PlayerTriggerSubject internal constructor(private val player: Player) {
    fun placesSticker(
        kind: com.wingedsheep.sdk.model.StickerKind? = null,
        onCreature: Boolean = false,
        onSelf: Boolean = false,
        excludeKind: com.wingedsheep.sdk.model.StickerKind? = null,
    ): TriggerSpec = spec(
        EventPattern.StickerPlaced(player, kind, onCreature, excludeKind),
        if (onSelf) TriggerBinding.SELF else TriggerBinding.ANY,
    )


    private fun attraction(kind: com.wingedsheep.sdk.scripting.VariantEventKind, binding: TriggerBinding = TriggerBinding.ANY): TriggerSpec {
        only("Attraction", Player.You)
        return spec(EventPattern.Variant(kind), binding)
    }

    fun opensAttraction() = attraction(com.wingedsheep.sdk.scripting.VariantEventKind.OPEN)
    fun visitsAttraction() = attraction(com.wingedsheep.sdk.scripting.VariantEventKind.VISIT)
    fun visitsThisAttraction() = attraction(com.wingedsheep.sdk.scripting.VariantEventKind.VISIT, TriggerBinding.SELF)
    fun claimsPrize() = attraction(com.wingedsheep.sdk.scripting.VariantEventKind.PRIZE)
    fun rollsToVisit(result: Int? = null) = spec(EventPattern.DieRolledEvent(player, result, result, visitRoll = true))

    fun makesRandomChoice(): TriggerSpec = spec(EventPattern.RandomChoiceEvent(player))

    /** A coin flip, optionally only one won or lost. A heads-or-tails flip is neither, so it matches only `won = null`. */
    fun flipsCoin(won: Boolean? = null): TriggerSpec =
        spec(EventPattern.CoinFlippedEvent(player, won))

    /**
     * Each die is a separate trigger, optionally restricted to an inclusive result interval and/or
     * to the face the die displays before modifiers — `naturalResult = 20` is "whenever you roll a
     * natural 20" (Critical Hit).
     */
    fun rollsDie(minimumResult: Int? = null, maximumResult: Int? = null, naturalResult: Int? = null, highestNatural: Boolean = false, ordinalThisTurn: Int? = null): TriggerSpec {
        only("rollsDie", Player.You, Player.EachOpponent, Player.Each, Player.Any)
        return spec(EventPattern.DieRolledEvent(player, minimumResult, maximumResult, naturalResult = naturalResult, highestNatural = highestNatural, ordinalThisTurn = ordinalThisTurn))
    }

    /**
     * "Whenever [player] roll(s) one or more dice" — one trigger per roll instruction, however many
     * dice it rolled. Read the batch with `DynamicAmounts.triggerHighestDieResult()`.
     */
    fun rollsDice(): TriggerSpec {
        only("rollsDice", Player.You, Player.EachOpponent, Player.Each, Player.Any)
        return spec(EventPattern.DieRolledEvent(player, batch = true))
    }

    private fun spec(event: EventPattern, binding: TriggerBinding = TriggerBinding.ANY) =
        TriggerSpec(event = event, binding = binding)

    private fun only(verb: String, vararg allowed: Player) {
        require(player in allowed) { "Triggers.<player>.$verb() supports ${allowed.joinToString()}, not $player" }
    }

    // ---- Turn structure ----------------------------------------------------------------------

    /**
     * "at the beginning of <player>'s [step]" — `Triggers.you.beginningOf(Step.UPKEEP)`,
     * `Triggers.anyPlayer.beginningOf(Step.END)` ("each end step"). [Step.BEGIN_COMBAT] is "the
     * beginning of combat", [Step.END_COMBAT] "end of combat" (CR 511.1).
     */
    fun beginningOf(step: Step): TriggerSpec = spec(StepEvent(step, player))

    /**
     * "At the beginning of your first upkeep" (The Noble Serpent). For [Triggers.anyPlayer] it is "the
     * first upkeep of the game": one upkeep, not each player's own first (Two Streams Facility).
     */
    fun beginningOfFirstUpkeep(): TriggerSpec = spec(StepEvent(Step.UPKEEP, player, firstUpkeepOfGame = true))

    // ---- Spells and abilities ----------------------------------------------------------------

    /**
     * "casts a [spell] spell". [requires] is a conjunctive set of [SpellCastPredicate]s — from a
     * zone, kicked, paid with Treasure mana, targets this / a matching object.
     */
    fun casts(
        spell: GameObjectFilter = GameObjectFilter.Any,
        requires: Set<SpellCastPredicate> = emptySet(),
    ): TriggerSpec = spec(SpellCastEvent(spellFilter = spell, player = player, requires = requires))

    /**
     * "copies a [spell] spell" — a copy put onto the stack under this player's control (CR 707.10).
     * Copies aren't cast, so [casts] never sees them.
     */
    fun copies(spell: GameObjectFilter = GameObjectFilter.Any): TriggerSpec =
        spec(SpellCopiedEvent(spellFilter = spell, player = player))

    /**
     * "casts or copies a [spell] spell" — magecraft's trigger (`castsOrCopies(GameObjectFilter.InstantOrSorcery)`).
     * One ability with two events, so a per-turn resolution tally counts both.
     */
    fun castsOrCopies(spell: GameObjectFilter = GameObjectFilter.Any): TriggerSpec =
        Triggers.or(casts(spell), copies(spell))

    /**
     * "casts their [n]th [spell] spell each turn" — counts casts, not resolutions (The Queen of Dale:
     * `anOpponent.castsNth(1, GameObjectFilter.Noncreature)`).
     */
    fun castsNth(n: Int, spell: GameObjectFilter? = null): TriggerSpec =
        spec(NthSpellCastEvent(nthSpell = n, player = player, spellFilter = spell))

    /**
     * "chooses one or more targets" — casting a spell, activating an ability, or putting a triggered
     * ability on the stack with a target. The triggering entity is that spell or ability (Psychic
     * Battle).
     */
    fun choosesTargets(): TriggerSpec = spec(TargetsChosenEvent(player = player))

    /**
     * "Whenever [player] become(s) the target of a spell or ability" — the player-only half of the
     * becomes-target family (CR 115.10 — a player can be a target): `Triggers.you.becomesTarget(byOpponent
     * = true)` is "whenever you become the target of a spell or ability an opponent controls" (Amulet of
     * Safekeeping). No permanent fires it; for "you or a permanent you control" use the object subject
     * with `players = Player.You` instead (Valkmira, Protector's Shield). [byYou] / [byOpponent] narrow who
     * controls the targeting object, [spellsOnly] / [abilitiesOnly] what it is, [of] which kind of spell
     * or source permanent. The targeting spell or ability is `EffectTarget.TargetingSource` in the effect.
     */
    fun becomesTarget(
        of: GameObjectFilter? = null,
        byYou: Boolean = false,
        byOpponent: Boolean = false,
        spellsOnly: Boolean = false,
        abilitiesOnly: Boolean = false,
        activatedOnly: Boolean = false,
    ): TriggerSpec {
        only("becomesTarget", Player.You, Player.EachOpponent, Player.Each)
        return spec(
            BecomesTargetEvent(
                byYou = byYou,
                byOpponent = byOpponent,
                spellsOnly = spellsOnly,
                playerTargets = player,
                abilitiesOnly = abilitiesOnly || activatedOnly,
                activatedOnly = activatedOnly,
                sourceFilter = of,
                includeObjectTargets = false,
            )
        )
    }

    /**
     * "a spell or ability is put onto the stack" (Grip of Chaos) — by any player, so only
     * [Triggers.anyPlayer].
     */
    fun putsSpellOrAbilityOnStack(): TriggerSpec {
        only("putsSpellOrAbilityOnStack", Player.Each)
        return spec(SpellOrAbilityOnStackEvent)
    }

    /**
     * "activates an ability". Non-mana abilities only by default (CR 605 / 606) —
     * [includeManaAbilities] is the unqualified "an ability of a creature" wording (Elrond,
     * Moon-Reader), [excludeManaAbilities] the explicit exhaust "isn't a mana ability" one.
     * [of] scopes the ability's source permanent; [targeting] is "an ability that targets a creature
     * or player"; [loyalty] / [minLoyaltyRemoved] are loyalty abilities (CR 606.4, a −X counts X);
     * [onceOnlyKind] is "an exhaust / power-up / boast ability" (CR 702.177 / 702.193 / 702.142 —
     * `OnceOnlyAbilityKind.BOAST` for Frenzied Raider's "whenever you activate a boast ability");
     * [tapInCost] is "with / without {T} in its
     * activation cost" — the Antiquities "without {T}" wording counts mana abilities too, so it pairs
     * with [includeManaAbilities]. [keywords] is
     * "a [keyword] ability" — `keywords = setOf(Keyword.NINJUTSU)` for "whenever you activate a ninjutsu
     * ability" (Satoru Umezawa), `setOf(Keyword.ETERNALIZE, Keyword.EMBALM)` for "an eternalize or
     * embalm ability" (Vizier of the Anointed).
     */
    fun activatesAbility(
        of: GameObjectFilter? = null,
        targeting: Recipient? = null,
        loyalty: Boolean = false,
        minLoyaltyRemoved: Int = 0,
        onceOnlyKind: OnceOnlyAbilityKind? = null,
        includeManaAbilities: Boolean = false,
        excludeManaAbilities: Boolean = false,
        tapInCost: TapSymbolInCost? = null,
        keywords: Set<com.wingedsheep.sdk.core.Keyword> = emptySet(),
        paidWithManaFrom: com.wingedsheep.sdk.core.Subtype? = null,
        requireXInCost: Boolean = false,
        requireSacrificeInCost: Boolean = false,
        minimumManaSpent: Int = 0,
    ): TriggerSpec = spec(
        AbilityActivatedEvent(
            player = player,
            targetMatch = targeting,
            sourceFilter = of,
            tapInCost = tapInCost,
            onceOnlyKind = onceOnlyKind,
            excludeManaAbilities = excludeManaAbilities,
            includeManaAbilities = includeManaAbilities,
            requireLoyalty = loyalty || minLoyaltyRemoved > 0,
            minLoyaltyRemoved = minLoyaltyRemoved,
            keywords = keywords,
            paidWithManaFrom = paidWithManaFrom,
            requireXInCost = requireXInCost,
            requireSacrificeInCost = requireSacrificeInCost,
            minimumManaSpent = minimumManaSpent,
        )
    )

    /**
     * "a creature you control attacking causes a triggered ability of that creature to trigger"
     * (Firebender Ascension) — the triggering ability is `EffectTarget.TriggeringEntity`.
     */
    fun attackTriggersAbility(): TriggerSpec =
        spec(AbilityTriggeredEvent(player = player, cause = AbilityTriggerCause.ATTACK))

    /**
     * "a permanent entering causes a triggered ability [player] controls to trigger" —
     * [Triggers.anyPlayer] for Strict Proctor's unscoped form. [ofEntering] keeps only abilities *of
     * the entering permanent*, which must match it ("a triggered ability of that creature", Aboleth Spawn). The triggering ability is
     * `EffectTarget.TriggeringEntity`.
     */
    fun permanentEnteringTriggersAbility(ofEntering: GameObjectFilter? = null): TriggerSpec =
        spec(AbilityTriggeredEvent(
            player = player, cause = AbilityTriggerCause.PERMANENT_ENTERING,
            sourceFilter = ofEntering, ofEntering = ofEntering != null
        ))

    /**
     * "the final chapter ability of a Saga [player] controls triggers" (Historian's Boon) — fires as
     * that chapter ability goes on the stack, even if it is later countered; compare
     * [sagaChapterResolves]. The triggering ability is `EffectTarget.TriggeringEntity`.
     */
    fun finalSagaChapterTriggers(): TriggerSpec =
        spec(AbilityTriggeredEvent(player = player, cause = AbilityTriggerCause.FINAL_SAGA_CHAPTER))

    // ---- Combat ------------------------------------------------------------------------------

    /**
     * "attacks [with one or more [with]]" — attackers are declared, once per combat.
     * [Triggers.you] is "whenever you attack"; [Triggers.anOpponent] is "whenever an opponent
     * attacks with …"; [Triggers.anyPlayer] is "whenever two or more creatures attack" (Argent
     * Dais) — any declaration; `Triggers.player(Player.EachOtherPlayer)` is "whenever another
     * player attacks with …" (Firemane Commando). A single creature attacking is
     * [ObjectTriggerSubject.attacks].
     */
    fun attacks(with: GameObjectFilter? = null, minAttackers: Int = 1): TriggerSpec {
        only("attacks", Player.You, Player.EachOpponent, Player.EachOtherPlayer, Player.Each)
        return spec(YouAttackEvent(minAttackers = minAttackers, attackerFilter = with, player = player))
    }

    /**
     * "attack **a player** [with one or more [with]]" — [Triggers.you] or [Triggers.anyPlayer]
     * (CR 508.3e). Fires once per player attacked by at least [minAttackers] matching creatures,
     * binding that player as `Player.TriggeringPlayer` ("that player"); attackers aimed at a
     * planeswalker or battle don't count. [attacked] scopes which attacked players count, relative
     * to the trigger's controller. "Whenever you attack a player" (Echoing Assault), "whenever one
     * or more Halflings you control attack a player" (Meriadoc Brandybuck); "whenever a player
     * attacks one of your opponents" is `Triggers.anyPlayer.attacksAPlayer(attacked =
     * Player.EachOpponent)`, its attacking player `Player.ActivePlayer` (Breena, the Demagogue).
     */
    fun attacksAPlayer(
        with: GameObjectFilter? = null,
        minAttackers: Int = 1,
        attacked: Player = Player.Each,
        includePlaneswalkers: Boolean = false
    ): TriggerSpec {
        only("attacksAPlayer", Player.You, Player.Each)
        require(attacked in setOf(Player.Each, Player.EachOpponent, Player.EachOtherPlayer)) {
            "Triggers.<player>.attacksAPlayer(attacked) supports Each, EachOpponent, EachOtherPlayer, not $attacked"
        }
        return spec(
            YouAttackEvent(
                minAttackers = minAttackers, attackerFilter = with, player = player,
                attackedPlayer = attacked, includePlaneswalkers = includePlaneswalkers,
            )
        )
    }

    /**
     * "is attacked" — "whenever one or more creatures attack you" ([Triggers.you]; [defenders]
     * widens it to "you and/or planeswalkers you control", or moves it to "whenever an opponent
     * attacks a planeswalker you control", once per attacked planeswalker) or "whenever one or more of
     * your opponents are attacked" ([Triggers.anOpponent]). Once per combat. [unblocked] is
     * "whenever one or more creatures attack you and aren't blocked" ([Triggers.you]; Coveted
     * Jewel) — it fires after blockers instead, and binds the attacking player as "that player".
     * `Triggers.player(Player.EnchantedPlayer).isAttacked()` is "whenever enchanted player is
     * attacked" on a Curse (Curse of Opulence); the attacking player is the triggering player.
     */
    fun isAttacked(
        minAttackers: Int = 1,
        defenders: AttackedDefenders = AttackedDefenders.YOU,
        unblocked: Boolean = false
    ): TriggerSpec = when (player) {
        Player.You -> spec(
            CreaturesAttackYouEvent(
                minAttackers = minAttackers,
                defenders = defenders,
                unblocked = unblocked
            )
        )
        Player.EachOpponent -> {
            require(defenders == AttackedDefenders.YOU) { "defenders is only supported for Triggers.you" }
            require(!unblocked) { "unblocked is only supported for Triggers.you" }
            spec(CreaturesAttackYourOpponentEvent(minAttackers = minAttackers))
        }
        Player.EnchantedPlayer -> {
            require(defenders == AttackedDefenders.YOU) { "defenders is only supported for Triggers.you" }
            require(!unblocked) { "unblocked is only supported for Triggers.you" }
            spec(CreaturesAttackYouEvent(minAttackers = minAttackers, attackedPlayer = Player.EnchantedPlayer))
        }
        else -> throw IllegalArgumentException("Triggers.<player>.isAttacked() supports you, anOpponent and player(EnchantedPlayer), not $player")
    }

    /** Whenever damage that would be dealt to this player is prevented. */
    fun damagePrevented(): TriggerSpec = spec(DamagePreventedEvent(player))

    /**
     * "is dealt damage [by a [by] source]" — [Triggers.you] only: any source, creature, burn spell
     * or artifact (Sun Droplet). `TRIGGER_DAMAGE_AMOUNT` is the damage dealt.
     *
     * Without [by], damage dealt simultaneously triggers once, for the total. With [by] it triggers
     * once per source, which is the triggering entity.
     */
    fun isDealtDamage(by: GameObjectFilter? = null, damageType: DamageType = DamageType.Any): TriggerSpec {
        only("isDealtDamage", Player.You)
        return spec(DealsDamageEvent(damageType = damageType, recipient = Recipient.You, sourceFilter = by))
    }

    /**
     * "one or more of your opponents are dealt combat damage", by any source — once per
     * combat-damage batch (Fblthp, Impossibly Lost). [Triggers.anOpponent] only; "one or more
     * creatures deal combat damage to you" is [BatchTriggerSubject.dealCombatDamageToYou].
     */
    fun isDealtCombatDamage(): TriggerSpec {
        only("isDealtCombatDamage", Player.EachOpponent)
        return spec(OpponentsDealtCombatDamageEvent)
    }

    // ---- Cards and lands ---------------------------------------------------------------------

    /**
     * "draws a card" — once per card (CR 121.2). [firstInDrawStep] skips (Orcish Bowmasters) or
     * keeps only (Wiretapping) the first card drawn in each of the drawer's own draw steps (CR 504.1).
     * [cyclingOf] keeps only draws a cycling ability of a card matching it causes (CR 702.29a).
     */
    fun draws(
        firstInDrawStep: DrawStepFirstCard = DrawStepFirstCard.INCLUDED,
        cyclingOf: GameObjectFilter? = null,
    ): TriggerSpec =
        spec(DrawEvent(player, firstInDrawStep = firstInDrawStep, cyclingOf = cyclingOf))

    /** "draws their [n]th card each turn" — once, even when one multi-card draw crosses it (CR 121.5: no "draw", no count). */
    fun drawsNth(n: Int): TriggerSpec = spec(NthCardDrawnEvent(nthCard = n, player = player))

    /** "draws a [card] card" for a player who reveals each card they draw — with `RevealChosenOpponentDraws` (Booby Trap). */
    fun revealsDraw(card: GameObjectFilter? = null): TriggerSpec {
        only("revealsDraw", Player.ChosenOpponent)
        return spec(CardRevealedFromDrawEvent(cardFilter = card, player = player))
    }

    /** "reveals a [card] card from the first draw of a turn" — with `RevealFirstDrawEachTurn` (Primitive Etchings). */
    fun revealsFirstDraw(card: GameObjectFilter? = null): TriggerSpec {
        only("revealsFirstDraw", Player.You)
        return spec(CardRevealedFromDrawEvent(cardFilter = card))
    }

    /**
     * "discards a [card] card" — once per card; [batch] is "one or more cards", once per discard
     * event (CR 603.2c). [firstTimeEachTurn] (batch only) is "for the first time each turn": the
     * turn's first matching discard by that player, read from turn history. Your own card
     * discarding itself is [ObjectTriggerSubject.isDiscarded].
     */
    fun discards(
        card: GameObjectFilter? = null,
        batch: Boolean = false,
        firstTimeEachTurn: Boolean = false,
        cause: ZoneChangeCause = ZoneChangeCause.Any,
    ): TriggerSpec =
        spec(DiscardEvent(player = player, cardFilter = card, batch = batch, firstTimeEachTurn = firstTimeEachTurn, cause = cause))

    /**
     * "mills a [card] card" — once per milled card; [batch] is "one or more [card] cards are
     * milled", once per mill instruction (CR 603.2c) — on `anOpponent`, once for each opponent who
     * milled — the matching cards captured. Only a real
     * mill counts (CR 701.17), never surveil or another library-to-graveyard move.
     */
    fun mills(card: GameObjectFilter? = null, batch: Boolean = false): TriggerSpec =
        spec(MillEvent(player = player, cardFilter = card, batch = batch))

    /**
     * "cycles a card"; [firstTimeEachTurn] is "for the first time each turn" — the player's first
     * cycle of the turn (Valiant Rescuer). This card being cycled is [ObjectTriggerSubject.isCycled].
     */
    fun cycles(firstTimeEachTurn: Boolean = false): TriggerSpec =
        spec(CycleEvent(player, firstTimeEachTurn = firstTimeEachTurn))

    /**
     * "plays a land [from anywhere other than [fromZoneOtherThan]]" (CR 305.1) — the land-play action,
     * not a land an effect puts onto the battlefield.
     */
    fun playsLand(fromZoneOtherThan: Zone? = null, excludeSelf: Boolean = false): TriggerSpec =
        spec(LandPlayedEvent(fromZoneOtherThan = fromZoneOtherThan, player = player, excludeSelf = excludeSelf))

    /** "plays a land from [zone]" — e.g. `playsLandFrom(Zone.EXILE)` for "plays a land from exile". */
    fun playsLandFrom(zone: Zone): TriggerSpec =
        spec(LandPlayedEvent(fromZone = zone, player = player))

    /** "is turned face up" for "a [filter] you control" — matched on its face-up characteristics (Perimeter Enforcer). */
    fun permanentTurnedFaceUp(filter: GameObjectFilter = GameObjectFilter.Any): TriggerSpec =
        spec(CreatureTurnedFaceUpEvent(player, filter))

    /** "searches their library" (CR 701.23) — fires even if nothing was found. */
    fun searchesLibrary(): TriggerSpec = spec(SearchLibraryEvent(player))

    /**
     * "a spell or ability causes <player> to shuffle their library" (CR 701.24) — never the game-rule
     * shuffles of setup (CR 103.2) and mulligans (CR 103.5).
     */
    fun shufflesLibrary(): TriggerSpec = spec(ShuffleLibraryEvent(player))

    // ---- Life and the game -------------------------------------------------------------------

    /**
     * "<player> get(s) one or more [type] counters" ([type] null = any kind) — counters placed on
     * the *player*, whoever put them: `Triggers.you.getsCounters(CounterType.ENERGY)` is "Whenever
     * you get one or more {E}" (Aether Revolt). "That many" is `DynamicAmounts.triggerCountersPlaced()`.
     * See [CountersPlacedEvent.recipient].
     */
    fun getsCounters(type: CounterType? = null): TriggerSpec {
        only("getsCounters", Player.You)
        return spec(CountersPlacedEvent(counterType = type, recipient = player))
    }

    /** "gains life [for the first time each turn]"; [cause] narrows it by what makes them gain it. */
    fun gainsLife(
        firstTimeEachTurn: Boolean = false,
        cause: LifeChangeCause = LifeChangeCause.Any,
        causedBySpell: GameObjectFilter? = null
    ): TriggerSpec = spec(LifeGainEvent(player, firstTimeEachTurn, cause, causedBySpell))

    /**
     * "loses life" — once per life-loss event; the amount is `TRIGGER_LIFE_LOST`. [batch] is "one or
     * more [players] lose life", once per simultaneous batch; [exactly] is "one or more [players]
     * each lose exactly N life" (Ob Nixilis, Captive Kingpin), summed per player over the batch and
     * always batched, unless a [cause] makes it one loss at a time ("a spell or ability you control
     * causes you to lose exactly 1 life", Sahir). [firstTimeEachTurn] is "loses life for the first time each turn" — only the
     * losing player's first life-loss event this turn, per-event only. See [LifeLossEvent].
     */
    fun losesLife(
        batch: Boolean = false,
        exactly: Int? = null,
        firstTimeEachTurn: Boolean = false,
        cause: LifeChangeCause = LifeChangeCause.Any,
    ): TriggerSpec = spec(LifeLossEvent(
        player, batch = batch || (exactly != null && cause == LifeChangeCause.Any), exactAmount = exactly,
        firstTimeEachTurn = firstTimeEachTurn, cause = cause
    ))

    /**
     * "pays life" (Font of Agonies) — once per life payment, never damage or a "loses N life"
     * effect; "that many" is `DynamicAmounts.triggerLifeLost()`. See [LifePaymentEvent].
     */
    fun paysLife(): TriggerSpec = spec(LifePaymentEvent(player))

    /** "loses the game" (CR 104.3). [capture] remembers the matching permanents they controlled. See [PlayerLostGameEvent]. */
    fun losesGame(requiredCounter: CounterType? = null, capture: GameObjectFilter? = null): TriggerSpec =
        spec(PlayerLostGameEvent(player, requiredCounter, capture))

    // ---- Permanents the player acts on -------------------------------------------------------

    /**
     * "sacrifices a [filter]" — once per permanent, the source included (CR 603.2c); [batch] is
     * "sacrifices one or more", once per batch. "Another" is [sacrificesAnother].
     */
    fun sacrifices(filter: GameObjectFilter = GameObjectFilter.Any, batch: Boolean = false): TriggerSpec =
        spec(PermanentsSacrificedEvent(filter = filter, sacrificedBy = player, perPermanent = !batch))

    /**
     * "sacrifices another [filter]" — once per permanent; the source sacrificing itself doesn't count.
     * [batch] is "sacrifices one or more other [filter]", once per batch (Forge Boss).
     */
    fun sacrificesAnother(filter: GameObjectFilter = GameObjectFilter.Any, batch: Boolean = false): TriggerSpec =
        spec(PermanentsSacrificedEvent(filter = filter, sacrificedBy = player, perPermanent = !batch), TriggerBinding.OTHER)

    /**
     * "taps an untapped [filter]" — a tap the player *caused* (an effect instructed them to tap),
     * never an opponent tapping their own creature; [batch] is "one or more".
     */
    fun taps(filter: GameObjectFilter, batch: Boolean = false): TriggerSpec =
        spec(TapEvent(filter = filter, batch = batch, tapper = player))

    /**
     * "exerts a [filter]" (CR 701.43a) — any exert, as an attack cost or an activated ability's
     * `Costs.Exert`, of any matching permanent, the source included; re-exerting an exerted one
     * (CR 701.43b) fires again. Vizier of the True: `Triggers.you.exerts(GameObjectFilter.Creature)`.
     */
    fun exerts(filter: GameObjectFilter = GameObjectFilter.Any): TriggerSpec {
        only("exerts", Player.You, Player.EachOpponent, Player.Each)
        return spec(ExertedEvent(filter = filter, exertedBy = player))
    }

    /**
     * "taps a [land] for mana" — a non-mana rider that uses the stack. A mana-adding version (Mana
     * Flare) is a triggered mana ability (CR 605.1b); author it as `AdditionalManaOnSourceTap`.
     */
    fun tapsLandForMana(land: GameObjectFilter? = null): TriggerSpec =
        spec(PermanentTappedForMana(player = player, permanentFilter = GameObjectFilter.Land.let { l -> land?.let(l::and) ?: l }))

    /**
     * "taps a [permanent] for mana" — [tapsLandForMana]'s general form, for any mana source: an
     * artifact (Treasure Nabber's "whenever an opponent taps an artifact for mana"), a creature, a
     * Treasure. The tapped permanent is the triggering entity (`EffectTarget.TriggeringEntity`).
     * Null is any permanent. Same stack-using rider as the land form; a mana-adding version is
     * `AdditionalManaOnSourceTap`.
     */
    fun tapsPermanentForMana(permanent: GameObjectFilter? = null): TriggerSpec =
        spec(PermanentTappedForMana(player = player, permanentFilter = permanent))

    /** "You create one or more [token] tokens" excludes copies of permanent spells. */
    fun createOneOrMoreTokens(token: GameObjectFilter = GameObjectFilter.Any): TriggerSpec {
        only("createOneOrMoreTokens", Player.You)
        return spec(PermanentsEnteredEvent(filter = token, createdOnly = true))
    }

    /** "creates a [token] token". */
    fun createsToken(token: GameObjectFilter? = null, firstTimeEachTurn: Boolean = false): TriggerSpec {
        require(!firstTimeEachTurn || token == null) { "First token creation counts tokens of every kind" }
        return spec(TokenCreationEvent(controller = player, tokenFilter = token, firstTimeEachTurn = firstTimeEachTurn))
    }

    /** "exploits a creature" — [nontoken] is "exploits a nontoken creature". */
    fun exploits(nontoken: Boolean = false): TriggerSpec =
        spec(ExploitedEvent(player = player, requireNontokenExploited = nontoken))

    // ---- Keyword actions ---------------------------------------------------------------------

    /** "commits a crime". */
    fun commitsCrime(): TriggerSpec = spec(CommitCrimeEvent(player))

    /** "gives a gift". */
    fun givesAGift(): TriggerSpec = spec(GiftGivenEvent(player))

    /** "scries" — `TRIGGER_SCRY_COUNT` is the number of cards looked at. */
    fun scries(): TriggerSpec = spec(ScriedEvent(player))

    /**
     * "a spell or ability [this player] controls counters a spell" — Baral, Chief of Compliance:
     * `Triggers.you.countersASpell()`. Fires only when a spell is actually countered: not for a
     * spell that can't be countered, nor one a replacement exiles instead (Guile); countering an
     * ability doesn't count. The countered spell is the triggering entity.
     */
    fun countersASpell(): TriggerSpec = spec(CounterSpellEvent(counterer = player))

    /**
     * "Whenever a spell you've cast is countered" (Multani's Presence): the player who cast it, whoever
     * counters or controls it now. A spell copy that was never cast has no caster.
     */
    fun hasSpellCountered(): TriggerSpec = spec(CounterSpellEvent(counterer = Player.Each, caster = player))

    /** "proliferates" (CR 701.34) — fires even when nothing was chosen. */
    fun proliferates(): TriggerSpec = spec(ProliferatedEvent(player))

    /**
     * "surveils" (CR 701.25); [firstTimeEachTurn] is "surveils for the first time each turn"
     * (Whispering Snitch).
     */
    fun surveils(firstTimeEachTurn: Boolean = false): TriggerSpec =
        spec(SurveiledEvent(player, firstTimeEachTurn = firstTimeEachTurn))

    /**
     * "faces a dilemma" — chooses one or more modes for a spell or ability (Elim Garak, Simple
     * Tailor). One event per mode choice, however many modes it took.
     */
    fun facesADilemma(): TriggerSpec = spec(DilemmaFacedEvent(player))

    /** "scries or surveils" (Matoya, Archon Elder). */
    fun scriesOrSurveils(): TriggerSpec = spec(ScriedOrSurveiledEvent(player))

    /** "discovers" (CR 701.57) — `TRIGGER_DISCOVER_VALUE` is the discover value. */
    fun discovers(): TriggerSpec = spec(DiscoveredEvent(player))

    /** "collects evidence" — never for a declined or impossible collection. */
    fun collectsEvidence(): TriggerSpec = spec(EvidenceCollectedEvent(player))

    /** "forages" (CR 701.59a) — never for a declined forage. */
    fun forages(): TriggerSpec = spec(ForagedEvent(player))

    /** "foretells a card" (CR 702.143a) — the special action, not casting a foretold card. */
    fun foretells(): TriggerSpec = spec(ForetoldEvent(player))

    /**
     * "investigates [for the first time each turn]" (CR 701.16a) — once per investigate, never for
     * a plain "create a Clue token".
     */
    fun investigates(firstTimeEachTurn: Boolean = false): TriggerSpec =
        spec(InvestigatedEvent(player, firstTimeEachTurn = firstTimeEachTurn))

    /** "solves a Case" (CR 719.3a) — once per Case, ever. */
    fun solvesACase(): TriggerSpec = spec(CaseSolvedEvent(player))

    /**
     * "clashes [and wins]" (CR 701.30) — also for a clash an opponent started. A payoff that only
     * *differs* on a win branches in its effect instead.
     */
    fun clashes(andWins: Boolean = false): TriggerSpec = spec(ClashedEvent(player, requireWin = andWins))

    /** "the Ring tempts <player>" (CR 701.54d); [bearerChosen] is "chooses a creature as your Ring-bearer". */
    fun isTemptedByTheRing(bearerChosen: Boolean = false): TriggerSpec =
        spec(RingTemptedEvent(player, requireBearerChosen = bearerChosen))

    /** "ventures into the dungeon" (CR 701.49) — once per venture, "venture into Undercity" included. */
    fun venturesIntoTheDungeon(): TriggerSpec = spec(VenturedIntoDungeonEvent(player))

    /** "completes a dungeon" (CR 309.7) — as the dungeon card is removed from the game. */
    fun completesADungeon(): TriggerSpec = spec(DungeonCompletedEvent(player))

    /** "takes the initiative" (CR 726) — fires again for a player who already had it (CR 726.5). */
    fun takesTheInitiative(): TriggerSpec =
        spec(DesignationTakenEvent(com.wingedsheep.sdk.core.PlayerDesignation.INITIATIVE, player))

    /** "becomes the monarch" (CR 725) — only when the title actually moves to the player. */
    fun becomesTheMonarch(): TriggerSpec =
        spec(DesignationTakenEvent(com.wingedsheep.sdk.core.PlayerDesignation.MONARCH, player))

    /** "waterbends, earthbends, firebends, or airbends" — once per bend whose type is in [types]. */
    fun bends(types: Set<BendType> = BendType.ALL): TriggerSpec = spec(BendPerformedEvent(player = player, types = types))

    /** "manifests dread" (CR 701.60) — the milled card is the captured collection. */
    fun manifestsDread(): TriggerSpec = spec(ManifestedDreadEvent(player))

    /** "expends [threshold]" — spends their [threshold]th total mana on spells this turn; once per turn. */
    fun expends(threshold: Int): TriggerSpec = spec(ExpendEvent(threshold, player))

    /** "fully unlocks a Room" (Eerie, DSK). */
    fun fullyUnlocksARoom(): TriggerSpec = spec(RoomFullyUnlockedEvent(player))

    /** "a chapter ability of a Saga <player> controls resolves"; [finalOnly] is the final chapter (Tom Bombadil). */
    fun sagaChapterResolves(finalOnly: Boolean = false): TriggerSpec =
        spec(SagaChapterResolvedEvent(player, finalChapterOnly = finalOnly))
}

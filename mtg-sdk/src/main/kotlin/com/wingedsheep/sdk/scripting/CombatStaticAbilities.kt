package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Prevents the affected permanents from attacking.
 * Use [GroupFilter.source] for "this creature can't attack", [GroupFilter.attachedCreature]
 * for Pacifism-style auras, or any battlefield filter for "Creatures can't attack" effects.
 */
@SerialName("CantAttack")
@Serializable
data class CantAttack(
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "${filter.description} can't attack"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * The affected permanents can't attack **you** — and, with [coversPlaneswalkers], planeswalkers
 * you control — but stay free to attack anyone else (CR 508.1c). The player-scoped sibling of
 * [CantAttack], and the attacker-side mirror of [CantBeAttackedBy]: that one names a *class* of
 * attackers from the defender's board, this one names *which creatures* through a [GroupFilter],
 * so it reaches a single creature, an enchanted creature, or a creature handed the restriction by
 * a resolving spell.
 *
 * "You" is the controller of the ability's source when printed (Vow of Duty's
 * `CantAttackYou(GroupFilter.attachedCreature(), coversPlaneswalkers = true)`); when granted with
 * `Effects.GrantStaticAbility`, it is the controller of the **granting effect**, frozen at
 * resolution — Promise of Loyalty's "each of those creatures can't attack you or planeswalkers you
 * control for as long as it has a vow counter on it" grants `CantAttackYou(coversPlaneswalkers =
 * true)` to each chosen creature with `Duration.WhileAffectedHasCounter(CounterType.VOW)`.
 *
 * [coversBattles] extends it to battles you control: "can't attack you or a permanent you control"
 * (Immortal Obligation).
 */
@SerialName("CantAttackYou")
@Serializable
data class CantAttackYou(
    val filter: GroupFilter = GroupFilter.source(),
    val coversPlaneswalkers: Boolean = false,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val protectedPlayer: Player = Player.You,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val previouslyAttackedThisTurn: Boolean = false,
    /** Restrict attacks only against matching planeswalkers of the protected player (not that player). */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val planeswalkersOnly: GameObjectFilter? = null,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val coversBattles: Boolean = false,
) : StaticAbility {
    init {
        require(protectedPlayer == Player.You || protectedPlayer == Player.OwnerOfSource)
    }
    override val description: String =
        if (planeswalkersOnly != null)
            "${filter.description} can't attack ${planeswalkersOnly.description} you control"
        else if (previouslyAttackedThisTurn)
            "${filter.description} can't attack a player it has already attacked this turn"
        else if (protectedPlayer == Player.OwnerOfSource)
            "${filter.description} can't attack its owner" +
                if (coversPlaneswalkers) " or planeswalkers its owner controls" else ""
        else "${filter.description} can't attack you${if (coversPlaneswalkers) " or planeswalkers you control" else ""}"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newDefenders = planeswalkersOnly?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newDefenders !== planeswalkersOnly)
            copy(filter = newFilter, planeswalkersOnly = newDefenders)
        else this
    }
}

/**
 * Forces the affected permanents to attack each combat if able.
 * Use [GroupFilter.source] for "this creature attacks each combat", or any battlefield
 * filter for "All creatures attack each combat if able" effects (e.g. Grand Melee).
 *
 * @property defender which defender the requirement points at — see [MustAttackDefender]. The
 *   default, [MustAttackDefender.Any], is met by attacking anything.
 * @property joins binds the group only once the proposed declaration contains that attacker
 *   (Magnetic Web, War's Toll, Viashino Bey). `null` binds every combat.
 */
@SerialName("MustAttack")
@Serializable
data class MustAttack(
    val filter: GroupFilter = GroupFilter.source(),
    val defender: MustAttackDefender = MustAttackDefender.Any,
    val joins: JoinAttackOf? = null
) : StaticAbility {
    init {
        require(defender != MustAttackDefender.Source) {
            "MustAttack can't name its source as the defender; only MustAttackGroupEffect can"
        }
        require(joins == null || defender == MustAttackDefender.Any) {
            "A MustAttack that joins another attacker can't also name a defender"
        }
    }

    override val description: String = when (joins) {
        JoinAttackOf.Source -> "If this creature attacks, ${filter.description} attack if able"
        JoinAttackOf.AnyMember -> "If any of ${filter.description} attack, all of them attack if able"
        JoinAttackOf.MemberWithSameController ->
            "If any of ${filter.description} attack, all of them that player controls attack if able"
        null -> defender.describe(filter.description)
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/** Whose attack brings the rest of a [MustAttack] group along. */
@Serializable
enum class JoinAttackOf {
    /** "If a creature with a magnet counter on it attacks, all creatures with magnet counters on them attack if able." */
    AnyMember,

    /**
     * "If a creature an opponent controls attacks, all creatures that opponent controls attack if
     * able." (War's Toll) A member's attack binds only the members its own controller controls, so
     * in a shared team turn (CR 805.10b) one teammate's attack leaves the other's creatures alone.
     */
    MemberWithSameController,

    /** "If this creature attacks, all creatures you control attack if able." */
    Source
}

/**
 * Whom a [MustAttack] requirement says the creature attacks. A requirement naming a defender is
 * obeyed only by attacking that defender, so attacking another is an error while the named one
 * could legally be attacked (CR 508.1d — obey as many requirements as possible); when it can't
 * be, the creature is under no requirement from this ability at all. [PlayerOtherThanYou] is the
 * exception: it names whom to avoid, and the creature attacks even when it can't avoid them.
 */
@Serializable
enum class MustAttackDefender(
    /** The words the requirement adds after "attack": "" for [Any]. */
    val phrase: String,
    /** A second requirement the wording adds after "each combat if able", if any. */
    val rider: String = ""
) {
    /** "attacks each combat if able" — any player, planeswalker or battle obeys it. */
    Any(""),

    /**
     * "attacks **an opponent with the most life among your opponents** each combat if able"
     * (Galactus, Devourer of Worlds): compared as attackers are declared, and a tied opponent will do.
     */
    OpponentWithMostLife(" an opponent with the most life among your opponents"),

    /** A player recorded during the draft, if still a legal defender. */
    NotedPlayer(" a player you noted during the draft"),

    /**
     * "attacks **a player** each combat if able" (Nahiri, the Unforgiving): attacking a
     * planeswalker or battle is an error while some player could legally be attacked. Mirrors the
     * player-only half of goad (CR 701.15b).
     */
    APlayer(" a player"),

    /**
     * "All creatures attack **enchanted creature's controller** each combat if able" (Public
     * Enemy): the named player is the projected controller of the permanent the ability's source
     * is attached to, read whenever attackers are declared. A creature that player controls can't
     * attack them, so it is under no requirement; neither is a creature that can't legally attack
     * that player. Unlike [Any] and [APlayer], the requirement is enforced at declaration rather
     * than projected, because whether it binds a creature depends on who is declaring. It means
     * something only on an attached source: granted to a creature attached to nothing, it names
     * nobody.
     */
    EnchantedCreatureController(" enchanted creature's controller"),

    /**
     * "attack each combat if able and attack **a player other than you** if able" (Kardur,
     * Doomscourge): two requirements, the goad pair of CR 701.15b without the goad designation. The
     * creature attacks even when every player it could attack is "you"; while some other player
     * could legally be attacked, attacking you (or a planeswalker you control) is an error. "You" is
     * the ability's controller — the holder's projected controller for a static, the resolving
     * effect's controller for a [com.wingedsheep.sdk.scripting.effects.MustAttackGroupEffect]. The
     * requirement points at players only, like goad's: attacking another player's planeswalker
     * doesn't break it. It stacks with goad, each naming its own player.
     */
    PlayerOtherThanYou("", rider = " and attack a player other than you if able"),

    /**
     * "creatures that player controls attack **Gideon Jura** if able" (Gideon Jura's +2): the
     * named defender is the planeswalker (or battle) that is the effect's source, fixed when a
     * [com.wingedsheep.sdk.scripting.effects.MustAttackGroupEffect] resolves. Like
     * [EnchantedCreatureController] it binds a creature only while that defender could legally be
     * attacked at no cost; once the source has left the battlefield — or became a new object — the
     * creature is under no requirement at all, not even to attack someone else. Only the group
     * effect accepts it: a printed [MustAttack] static has no use for it.
     */
    Source(" this permanent");

    /** "<subject> attack… each combat if able…" for a requirement on [subject]. */
    fun describe(subject: String): String = "$subject attack$phrase each combat if able$rider"
}

/**
 * The affected creatures are goaded for as long as this ability applies (CR 701.15b): each attacks
 * each combat if able and attacks a player other than its goader if able. The goader is the
 * holder's controller — Martial Impetus: "Enchanted creature gets +1/+1 and is goaded" is
 * [GroupFilter.attachedCreature], and the Aura's controller goads it. A goad from a resolving
 * [com.wingedsheep.sdk.scripting.effects.GoadEffect] stacks with this one per CR 701.15c; unlike
 * that designation, a static goad has no "until your next turn" — it ends when the ability does.
 */
@SerialName("Goaded")
@Serializable
data class Goaded(
    val filter: GroupFilter = GroupFilter.attachedCreature()
) : StaticAbility {
    override val description: String = "${filter.description} is goaded"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Prevents the affected permanents from blocking.
 * Use [GroupFilter.source] for "this creature can't block", or any battlefield filter
 * for "Beasts can't block" / "Creatures can't block" effects.
 */
@SerialName("CantBlock")
@Serializable
data class CantBlock(
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "${filter.description} can't block"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Forces the affected permanents to block each combat if able.
 * Used for enchantments like Grand Melee: "All creatures block each combat if able."
 */
@SerialName("MustBlock")
@Serializable
data class MustBlock(
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "${filter.description} block each combat if able"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/** How many of the creatures able to block an attacker a [MustBeBlocked] requirement asks for. */
@Serializable
enum class BlockerQuota {
    /** "Must be blocked if able": obeyed by one blocker or more. */
    AT_LEAST_ONE,

    /** "Must be blocked by two or more creatures if able" (Gorm the Great). */
    AT_LEAST_TWO,

    /**
     * "Must be blocked by exactly one creature if able" (Nacatl War-Pride): a second blocker breaks
     * the requirement. It is a requirement, not a restriction: where one blocker can't be obeyed
     * (menace) or a stronger requirement pulls more creatures in (Lure), the creature may be blocked
     * by several or by none.
     */
    EXACTLY_ONE,

    /** "All creatures able to block this creature do so" (Lure): one requirement per able blocker. */
    EVERY,
}

/**
 * Static counterpart of [com.wingedsheep.sdk.scripting.effects.MustBeBlockedEffect]: the source
 * creature must be blocked, by as many creatures as [quota] says, while this ability is active.
 * Typically wrapped in a [com.wingedsheep.sdk.scripting.ConditionalStaticAbility] when gated (e.g. on
 * `SourceIsRingBearer`, Frodo Baggins).
 *
 * [blockers] narrows which potential blockers can obey the requirement, evaluated with the
 * static's holder as the predicate source. With [BlockerQuota.EVERY] it is the set the Lure binds:
 * "All Walls able to block this creature do so" (Marble Priest) is
 * `MustBeBlocked(quota = BlockerQuota.EVERY, blockers = GameObjectFilter.Creature.withSubtype("Wall"))`,
 * and a blocker outside it stays free to block anything. With the other quotas, only a matching
 * blocker satisfies the "if able" requirement: "must be blocked by an Eldrazi if able" (Slayer's
 * Cleaver) is
 * `MustBeBlocked(filter = GroupFilter.attachedCreature(), blockers = GameObjectFilter.Creature.withSubtype("Eldrazi"))`
 * — one matching blocker is enough, and every other creature may block or not as it likes.
 */
@SerialName("MustBeBlockedStatic")
@Serializable
data class MustBeBlocked(
    val quota: BlockerQuota = BlockerQuota.AT_LEAST_ONE,
    val filter: GroupFilter? = null,
    val blockers: GameObjectFilter? = null,
) : StaticAbility {
    override val description: String = buildString {
        val subject = filter?.description ?: "This creature"
        append(
            when (quota) {
                BlockerQuota.AT_LEAST_ONE ->
                    if (blockers == null) "$subject must be blocked each combat if able"
                    else "$subject must be blocked by ${blockers.indefiniteArticle} " +
                        "${blockers.singularPermanentDescription} if able"
                BlockerQuota.AT_LEAST_TWO ->
                    "$subject must be blocked by two or more " +
                        "${blockers?.permanentNounPhrase(plural = true) ?: "creatures"} if able"
                BlockerQuota.EXACTLY_ONE ->
                    "$subject must be blocked by exactly one " +
                        "${blockers?.singularPermanentDescription ?: "creature"} if able"
                BlockerQuota.EVERY ->
                    if (blockers == null) "$subject must be blocked by all creatures able to block it"
                    else "All ${blockers.permanentNounPhrase(plural = true)} able to block " +
                        "${filter?.description ?: "this creature"} do so"
            }
        )
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter?.applyTextReplacement(replacer)
        val newBlockers = blockers?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newBlockers !== blockers) copy(filter = newFilter, blockers = newBlockers) else this
    }
}

/**
 * Creature assigns combat damage equal to its toughness rather than its power.
 * Conditional variant: only when toughness is greater than power.
 * Used for cards like Bark of Doran, Doran the Siege Tower, etc.
 *
 * The description reads off [filter], because this ability is not equipment-only: Doran and
 * Bedrock Tortoise scope it to a battlefield group, and The Kingpin of Crime grants that group form
 * to itself for a turn (see `Effects.GrantStaticAbility`). Hardcoding "equipped creature" here
 * rendered equipment flavour on every one of those.
 */
@SerialName("AssignDamageEqualToToughness")
@Serializable
data class AssignDamageEqualToToughness(
    val filter: GroupFilter = GroupFilter.attachedCreature(),
    val onlyWhenToughnessGreaterThanPower: Boolean = true
) : StaticAbility {
    override val description: String = when (filter.scope) {
        // The single-permanent scopes read naturally in the singular ("As long as X's toughness …
        // it assigns"); a battlefield group needs the plural, and takes its subject from the filter
        // exactly as CantAttack / CantBlock do.
        is Scope.Self, is Scope.AttachedTo -> {
            val subject = filter.description
            if (onlyWhenToughnessGreaterThanPower) {
                "As long as $subject's toughness is greater than its power, it assigns " +
                    "combat damage equal to its toughness rather than its power"
            } else {
                "${subject.replaceFirstChar(Char::uppercaseChar)} assigns combat damage equal to " +
                    "its toughness rather than its power"
            }
        }
        else -> buildString {
            append(filter.description.replaceFirstChar(Char::uppercaseChar))
            if (onlyWhenToughnessGreaterThanPower) {
                append(" with toughness greater than their power")
            }
            append(" assign combat damage equal to their toughness rather than their power")
        }
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Creatures this permanent's controller controls that are tapped to activate a Station
 * ability contribute their toughness (rather than their power), as long as toughness
 * is greater than power.
 *
 * Engine wiring (CR 702.184c): the station charge amount is its own node,
 * `DynamicAmount.StationCharge`, *not* a plain `EntityProperty(TappedAsCost, Power)` read — so
 * this substitution is confined to station abilities and never silently rewrites an unrelated
 * "tap a creature: do X equal to its power" ability. While a permanent with this static ability
 * is on the battlefield, the evaluator substitutes toughness for power when the tapped creature's
 * controller matches and toughness > power. The substitution is re-evaluated at resolution time
 * and uses last-known characteristics if the tapped creature has left the battlefield (Rule
 * 113.7a — Tapestry Warden 2025-07-25 rulings). A per-creature filter is not currently supported;
 * the override applies to all of the controller's creatures meeting the toughness > power condition.
 *
 * Used for Tapestry Warden: "Each creature you control with toughness greater than its
 * power stations permanents using its toughness rather than its power."
 */
@SerialName("StationUsingToughness")
@Serializable
data object StationUsingToughness : StaticAbility {
    override val description: String =
        "Each creature you control with toughness greater than its power stations permanents using its toughness rather than its power"
}

/**
 * This creature's combat damage may be divided as its controller chooses among
 * the defending player and/or any number of creatures they control.
 * Used for Butcher Orgg.
 *
 * Auto-assigns: lethal to each blocker in order, remainder to defending player.
 */
@SerialName("DivideCombatDamageFreely")
@Serializable
data class DivideCombatDamageFreely(
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String =
        "You may assign this creature's combat damage divided as you choose among defending player and/or any number of creatures they control"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * A creature may assign its combat damage as though it weren't blocked. When it is
 * blocked, its controller chooses, at each combat damage step it deals damage in, whether to
 * assign to its blockers or to the player, planeswalker or battle it is attacking.
 *
 * [filter] picks which creatures: the default [GroupFilter.source] is "this creature" (Thorn
 * Elemental); a battlefield-scoped group covers every creature it matches, evaluated against the
 * source's controller (Zilortha, Apex of Ikoria — "for each non-Human creature you control, you may
 * have that creature assign its combat damage as though it weren't blocked").
 *
 * [optional] false means the creature simply does so, and nobody is asked at combat damage: it is what
 * the printed text says (Outmaneuver), or the choice was already made: "you may have this creature assign its combat damage this turn
 * as though it weren't blocked" (Gurzigost) is decided as the ability resolves.
 */
@SerialName("AssignCombatDamageAsUnblocked")
@Serializable
data class AssignCombatDamageAsUnblocked(
    val filter: GroupFilter = GroupFilter.source(),
    val optional: Boolean = true,
) : StaticAbility {
    override val description: String = when {
        !optional ->
            "${filter.eachDescription.replaceFirstChar(Char::uppercaseChar)} assigns its combat damage as though it weren't blocked"
        filter.scope is Scope.Battlefield ->
            "For each ${filter.baseFilter.description}, you may have that creature assign its combat damage as though it weren't blocked"
        else -> "You may have ${filter.description} assign its combat damage as though it weren't blocked"
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * If this creature is unblocked, its controller may have it assign all its combat damage to one
 * creature the defending player controls instead of to the player, planeswalker or battle it is
 * attacking. Used for Cunning Giant.
 *
 * The mirror of [AssignCombatDamageAsUnblocked]: that one lets a *blocked* creature skip its
 * blockers, this one lets an *unblocked* creature reach a creature that isn't blocking it. The
 * choice is made as combat damage is assigned, once per combat damage step (CR 510.1), among the
 * creatures the defending player controls at that moment — for a battle, its protector's (CR 508.5).
 */
@SerialName("AssignUnblockedCombatDamageToDefendingCreature")
@Serializable
data class AssignUnblockedCombatDamageToDefendingCreature(
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String =
        "If this creature is unblocked, you may have it assign its combat damage to a creature defending player controls"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * This creature can't attack unless a condition is met.
 * Checked at attack declaration time when the defending player is known.
 *
 * The condition is evaluated with "you" = the creature's controller and
 * "opponent" = the defending player.
 *
 * @property condition The condition that must be met for the creature to attack
 * @property filter What this ability applies to
 */
/**
 * "You may exert this creature as it attacks." (CR 701.43d) — an *optional* cost to attack
 * (CR 508.1g): as attackers are declared, the controller chooses whether to exert each declared
 * attacker carrying it. Exerting (CR 701.43a) means the creature won't untap during its
 * controller's next untap step; a creature can be exerted even if it was already exerted
 * (CR 701.43b), and the choice is still offered.
 *
 * The "When you do, …" paragraph printed with it is a triggered ability linked to this static
 * (CR 607.2h): author it as `Triggers.self.exertedAsItAttacks()`. That trigger fires only for an
 * exert chosen through this ability, never for an exert paid as an activated ability's cost
 * (`Costs.Exert`).
 *
 * Read off the card definition like [CantAttackUnlessPermanentCost]; a face-down creature or one that
 * has lost all abilities isn't offered the choice.
 *
 * [onlyIfNotExertedThisTurn] is the "If this creature hasn't been exerted this turn, you may exert
 * it as it attacks" template: the choice isn't offered to a creature exerted earlier this turn, by
 * any means — an earlier attack's exert or an activated ability's `Costs.Exert` alike.
 *
 * Hydra Trainer (MH3); Combat Celebrant (AKH) with [onlyIfNotExertedThisTurn].
 */
@SerialName("ExertAsItAttacks")
@Serializable
data class ExertAsItAttacks(
    val onlyIfNotExertedThisTurn: Boolean = false,
) : StaticAbility {
    override val description: String = if (onlyIfNotExertedThisTurn) {
        "If this creature hasn't been exerted this turn, you may exert it as it attacks"
    } else {
        "You may exert this creature as it attacks"
    }
}

/**
 * This creature can't attack unless its controller pays [count] permanents matching [filter] they
 * control, the way [action] names, as attackers are declared — Leviathan's "this creature can't
 * attack unless you sacrifice two Islands" ([AttackPermanentCostAction.SACRIFICE]), Floodtide
 * Serpent's "can't attack unless you return an enchantment you control to its owner's hand"
 * ([AttackPermanentCostAction.RETURN_TO_HAND]).
 *
 * A **cost**, not a condition, which is why it is not [CantAttackUnless]: merely controlling two
 * Islands is not enough, they have to go. It is also not an *optional* attack cost (CR 508.1g,
 * "costs a player may pay as a creature attacks"): the clause is a restriction checked at
 * CR 508.1c, and its cost is determined and paid at CR 508.1h–j. CR 508.1d is the reason an
 * unpayable one simply keeps the creature home rather than making the whole declaration illegal.
 * The declaration is illegal up front when the controller doesn't control enough matching
 * permanents to pay (a cost you can't pay can't be paid), and otherwise the declare-attackers step
 * pauses for the choice of which to pay with, in the same window the generic-mana [AttackTax]
 * pauses to be paid. The attacking creature itself is never eligible, except under an [attackers] tax.
 *
 * Unlike [CantAttackOrBlockUnlessPay] this has no blocking half: the printed lines are attack-only,
 * and a blocking sibling would need its own pause in the blocker step.
 */
@SerialName("CantAttackUnlessPermanentCost")
@Serializable
data class CantAttackUnlessPermanentCost(
    val filter: GameObjectFilter,
    val count: Int = 1,
    val action: AttackPermanentCostAction = AttackPermanentCostAction.SACRIFICE,
    /**
     * Null: only this creature owes the cost. Otherwise every attacking creature matching this filter does,
     * whoever controls it — "Green creatures can't attack unless their controller sacrifices a land for each
     * green creature they control that's attacking" (Flooded Woodlands). An attacker may then pay with itself.
     */
    val attackers: GameObjectFilter? = null,
) : StaticAbility {
    override val description: String = if (attackers != null) {
        "${attackers.description} can't attack unless their controller sacrifices " +
            "$count ${filter.description} for each such attacker"
    } else when (action) {
        AttackPermanentCostAction.SACRIFICE ->
            "can't attack unless you sacrifice $count ${filter.description}"
        AttackPermanentCostAction.RETURN_TO_HAND ->
            "can't attack unless you return $count ${filter.description} you control to its owner's hand"
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newAttackers = attackers?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newAttackers !== attackers) copy(filter = newFilter, attackers = newAttackers) else this
    }
}

/**
 * What a [CantAttackUnlessPermanentCost] does with the permanents its controller pays with. Not
 * [com.wingedsheep.sdk.scripting.costs.PermanentCostAction]: that one prices variable-count spell
 * and ability costs (exile/sacrifice/tap), and this cost never taps or exiles
 * (tapping other creatures to attack is [CantAttackOrBlockUnlessPay.tapUndeclared]).
 */
@Serializable
enum class AttackPermanentCostAction {
    /** "…unless you sacrifice two Islands" (Leviathan). Fires sacrifice and dies triggers. */
    SACRIFICE,

    /** "…unless you return an enchantment you control to its owner's hand" (Floodtide Serpent). */
    RETURN_TO_HAND,
}

/**
 * The creatures [filter] covers can't attack unless [condition] holds, read relative to the
 * defender each attacker is declared against (CR 508.1c): `Player.DefendingPlayer` in the condition
 * is the player being attacked (or the controller/protector of the attacked planeswalker/battle).
 *
 * The default `GroupFilter.source()` is the creature's own restriction (Deep-Sea Serpent, Goblin
 * Goon); any other filter is a global restriction printed on another permanent, resolved relative
 * to that permanent — "Creatures can't attack a player unless that player cast a spell or put a
 * nontoken permanent onto the battlefield during their last turn" (Arboria) is
 * `CantAttackUnless(condition, GroupFilter.AllCreatures, coversPlaneswalkers = false)`.
 */
@SerialName("CantAttackUnless")
@Serializable
data class CantAttackUnless(
    val condition: Condition,
    val filter: GroupFilter = GroupFilter.source(),
    /**
     * Whether the restriction also governs attacking a planeswalker or battle. `true` (the
     * default) reads the condition against the defending player whichever of their objects is
     * attacked ("can't attack unless defending player controls an Island"); `false` is the
     * "can't attack **a player** unless …" wording, which leaves planeswalkers and battles free
     * to attack (Arboria). Same axis as [CantAttackYou.coversPlaneswalkers].
     */
    val coversPlaneswalkers: Boolean = true,
    /** Permanent types excluded even when the defending player satisfies [condition]. */
    val excludedDefenderTypes: Set<com.wingedsheep.sdk.core.CardType> = emptySet(),
) : StaticAbility {
    override val description: String =
        if (coversPlaneswalkers) "can't attack unless ${condition.description}"
        else "can't attack a player unless ${condition.description}"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newCondition = condition.applyTextReplacement(replacer)
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newCondition === condition && newFilter === filter) this
        else copy(condition = newCondition, filter = newFilter)
    }
}

/**
 * This creature can't attack unless another creature being declared as an attacker in the
 * same declaration matches [coAttackerFilter]. Used for cards like Scarred Puma
 * ("This creature can't attack unless a black or green creature also attacks").
 *
 * Unlike [CantAttackUnless], this restriction depends on the set of co-attackers rather than
 * on the defending player, so it is checked against the full proposed attacker group at
 * declaration time. The creature itself is never counted as its own co-attacker.
 *
 * @property coAttackerFilter The filter a *different* attacking creature must match.
 * @property filter The creatures it binds: itself by default, or e.g. the enchanted creature
 *   ([GroupFilter.attachedCreature], Sightless Brawler bestowed).
 */
@SerialName("CantAttackUnlessCoAttacker")
@Serializable
data class CantAttackUnlessCoAttacker(
    val coAttackerFilter: com.wingedsheep.sdk.scripting.GameObjectFilter,
    val filter: GroupFilter = GroupFilter.source(),
    val minimum: Int = 1
) : StaticAbility {
    override val description: String = if (minimum == 1) "can't attack unless ${coAttackerFilter.description} also attacks"
        else "can't attack unless at least $minimum other creatures also attack"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newCoAttackerFilter = coAttackerFilter.applyTextReplacement(replacer)
        return if (newFilter !== filter || newCoAttackerFilter !== coAttackerFilter)
            copy(filter = newFilter, coAttackerFilter = newCoAttackerFilter) else this
    }
}

/**
 * "This creature can only attack alone" (Master of Cruelties): a declaration that has this
 * creature attacking along with any other creature is illegal (CR 508.1c). "Attacks alone" means
 * it is the only creature declared as an attacker (CR 506.5), so a creature put onto the
 * battlefield attacking afterwards changes nothing.
 *
 * The inverse of [CantAttackUnlessCoAttacker] with the bare `Creature` filter. Like that one it
 * depends on the whole declared attacker set, so it is checked against the declaration, and it
 * weighs into CR 508.1d: when the creature, or the others, are required to attack, the declaration
 * that obeys more requirements wins — another creature that must attack does, and this one stays
 * home (the card's ruling).
 *
 * The engine reads it with [filter] scoped to the creature itself — printed on
 * it, or on a token through its granted static abilities. A face-down creature or one that has
 * lost its abilities is unrestricted.
 *
 * @property filter What this ability applies to.
 */
@SerialName("CanOnlyAttackAlone")
@Serializable
data class CanOnlyAttackAlone(
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "This creature can only attack alone"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * This creature can't block unless a condition is met.
 * Checked separately for each attacker the creature would block.
 *
 * The condition is evaluated with "you" = the creature's controller. The attacking player is
 * `Player.ControllerOfIterationEntity`; `Player.EachOpponent` still means every opponent.
 *
 * @property condition The condition that must be met for the creature to block
 * @property filter What this ability applies to
 */
@SerialName("CantBlockUnless")
@Serializable
data class CantBlockUnless(
    val condition: Condition,
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "can't block unless ${condition.description}"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newCondition = condition.applyTextReplacement(replacer)
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newCondition === condition && newFilter === filter) this
        else copy(condition = newCondition, filter = newFilter)
    }
}

/**
 * This creature can't block unless another creature being declared as a blocker in the same
 * declaration matches [coBlockerFilter]. The blocking sibling of [CantAttackUnlessCoAttacker];
 * together they model "can't attack or block alone" (Toby's Beast token — pass
 * [com.wingedsheep.sdk.scripting.GameObjectFilter.Creature] for the bare "alone" form, where any
 * other declared blocker satisfies it).
 *
 * Like [CantAttackUnlessCoAttacker], this restriction depends on the set of co-blockers rather
 * than on the attacking player, so it is checked against the full proposed blocker group at
 * declaration time (CR 509.1b). The co-blocker need not block the same attacker — it only has to
 * be declared as a blocker this combat. The creature itself is never counted as its own co-blocker.
 *
 * @property coBlockerFilter The filter a *different* blocking creature must match.
 * @property filter What this ability applies to.
 */
@SerialName("CantBlockUnlessCoBlocker")
@Serializable
data class CantBlockUnlessCoBlocker(
    val coBlockerFilter: com.wingedsheep.sdk.scripting.GameObjectFilter,
    val filter: GroupFilter = GroupFilter.source(),
    val minimum: Int = 1
) : StaticAbility {
    override val description: String = if (minimum == 1) "can't block unless ${coBlockerFilter.description} also blocks"
        else "can't block unless at least $minimum other creatures also block"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newCoBlockerFilter = coBlockerFilter.applyTextReplacement(replacer)
        return if (newFilter !== filter || newCoBlockerFilter !== coBlockerFilter)
            copy(filter = newFilter, coBlockerFilter = newCoBlockerFilter) else this
    }
}

/**
 * Creatures can't attack you unless their controller pays a mana tax (generic, coloured or
 * Phyrexian) for each attacking creature. Used for Ghostly Prison, Propaganda, Windborn Muse,
 * Domain-scaled variants like Collective Restraint, and Norn's Annex's {W/P}.
 *
 * Only attacks on this permanent's controller are taxed — "creatures can't attack you" — unless
 * [coversPlaneswalkers] widens it to "you or planeswalkers you control" (Archangel of Tithes, Baird).
 * [coversAllDefenders] instead taxes every attacker, including creatures attacking battles
 * and players other than the controller (War Tax). Several taxes stack additively.
 *
 * The per-attacker amount is a [DynamicAmount] so it can scale with game state
 * (e.g., [com.wingedsheep.sdk.dsl.DynamicAmounts.domain] for "{X} where X is your
 * domain"). Evaluated with the source permanent's controller as "you".
 *
 * An optional [condition] gates the whole tax on the source permanent's state — evaluated
 * with the source permanent as "you"/source. Used for Archangel of Tithes
 * ("As long as this creature is untapped, …") via [com.wingedsheep.sdk.dsl.Conditions.SourceIsUntapped].
 * When null (the default) the tax is always active (Ghostly Prison, Propaganda, Windborn Muse).
 *
 * A tax that names coloured or Phyrexian mana — Norn's Annex's "unless their controller pays {W/P}
 * for each of those creatures" — puts those symbols in [manaPerAttacker].
 * The two parts add: each attacker owes `{amountPerAttacker}` generic plus [manaPerAttacker]. A
 * Phyrexian symbol in the tax may be paid with 2 life (CR 107.4f) like any other cost's.
 *
 * @property amountPerAttacker Generic mana to pay per attacking creature.
 * @property condition Optional gate on the source's state; tax is inactive when it fails.
 * @property coversPlaneswalkers Also tax attacks on planeswalkers the controller controls.
 * @property manaPerAttacker Fixed non-generic symbols owed per attacking creature, on top of the
 *   generic [amountPerAttacker] (which alone carries the generic part). Empty for the generic-only taxes.
 */
@SerialName("AttackTax")
@Serializable
data class AttackTax(
    val amountPerAttacker: DynamicAmount = DynamicAmount.Fixed(0),
    val condition: Condition? = null,
    val coversPlaneswalkers: Boolean = false,
    val manaPerAttacker: ManaCost = ManaCost.ZERO,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val lifePerAttacker: Int = 0,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val coversPlayer: Boolean = true,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val coversAllDefenders: Boolean = false,
) : StaticAbility {
    init {
        require(manaPerAttacker.genericAmount == 0) { "AttackTax's generic part goes in amountPerAttacker, not manaPerAttacker" }
        require(lifePerAttacker >= 0)
    }

    override val description: String = buildString {
        if (condition != null) append("As long as ${condition.description}, ")
        append("creatures can't attack")
        if (!coversAllDefenders) {
            if (coversPlayer) append(" you")
            if (coversPlaneswalkers) append(if (coversPlayer) " or planeswalkers you control" else " planeswalkers you control")
        }
        val manaPrice = when {
            lifePerAttacker > 0 && manaPerAttacker.isEmpty() && amountPerAttacker == DynamicAmount.Fixed(0) -> ""
            manaPerAttacker.isEmpty() -> "{${amountPerAttacker.description}}"
            amountPerAttacker == DynamicAmount.Fixed(0) -> manaPerAttacker.toString()
            else -> "{${amountPerAttacker.description}}$manaPerAttacker"
        }
        val price = listOfNotNull(
            manaPrice.ifEmpty { null }, if (lifePerAttacker > 0) "$lifePerAttacker life" else null
        ).joinToString(" and ")
        append(" unless their controller pays $price for each ")
        append(when {
            coversAllDefenders -> "attacking creature"
            coversPlaneswalkers -> "of those creatures"
            else -> "creature they control that's attacking you"
        })
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newAmountPerAttacker = amountPerAttacker.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        return if (newAmountPerAttacker === amountPerAttacker && newCondition === condition) this
        else copy(amountPerAttacker = newAmountPerAttacker, condition = newCondition)
    }
}

/**
 * This permanent can't attack or block unless its controller pays [amount] generic mana or
 * taps that many matching undeclared permanents as part of the declaration.
 *
 * The self-scoped counterpart of [AttackTax] and [BlockTax], which tax *other* players' creatures
 * from the side of the board they are aimed at. Here the taxed creature and the taxing permanent
 * are the same object, so there is no filter and no per-attacker multiplier: the amount is what
 * this one creature costs to send.
 *
 * Used for Myr Prototype ("This creature can't attack or block unless you pay {1} for each +1/+1
 * counter on it"), where [amount] counts the source's own counters — the reason the amount is a
 * [DynamicAmount] rather than an `Int`, since the price changes every upkeep.
 *
 * @property amount Price per declaration, evaluated with the creature as the source.
 * @property tapUndeclared When set, pay by tapping this many untapped permanents you control
 *           matching the filter that weren't declared as attackers or blockers this combat.
 */
@SerialName("CantAttackOrBlockUnlessPay")
@Serializable
data class CantAttackOrBlockUnlessPay(
    val amount: DynamicAmount,
    /**
     * Whether the tax also applies to declaring this creature as a *blocker*. True (the default) is
     * the printed "can't attack or block unless …" of Myr Prototype; set false for the attack-only
     * wording — Brainwash's "Enchanted creature can't attack unless its controller pays {3}".
     *
     * A separate flag rather than a separate ability because the two wordings differ in exactly one
     * clause and share every other rule: same per-creature charge, same payment step, same
     * evaluation source.
     */
    val appliesToBlocking: Boolean = true,
    val appliesToAttacking: Boolean = true,
    /** Only charge for blocking if at least one assigned attacker matches (Hipparion). */
    val blockedAttackers: GameObjectFilter? = null,
    val tapUndeclared: GameObjectFilter? = null,
) : StaticAbility {
    override val description: String = buildString {
        append("can't ")
        if (appliesToAttacking) append("attack")
        if (appliesToAttacking && appliesToBlocking) append(" or ")
        if (appliesToBlocking) append("block")
        blockedAttackers?.let { append(" ${it.description}") }
        if (tapUndeclared == null) append(" unless you pay {${amount.description}}")
        else append(" unless you tap ${amount.description} untapped ${tapUndeclared.description} you control " +
            "not declared as an attacker or blocker this combat")
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newAmount = amount.applyTextReplacement(replacer)
        val newBlockedAttackers = blockedAttackers?.applyTextReplacement(replacer)
        val newTap = tapUndeclared?.applyTextReplacement(replacer)
        return if (newAmount === amount && newBlockedAttackers === blockedAttackers && newTap === tapUndeclared) this
        else copy(amount = newAmount, blockedAttackers = newBlockedAttackers, tapUndeclared = newTap)
    }
}

/**
 * Creatures can't block unless their controller pays generic mana for each blocking creature.
 * The defending side of Archangel of Tithes' second ability
 * ("creatures can't block unless their controller pays {1} for each of those creatures").
 *
 * Unlike [AttackTax] (a defender-side restriction tied to who is being attacked), this is a
 * *global* restriction: while any permanent with this ability — whose optional [condition]
 * holds — is on the battlefield, every declared blocker is taxed [amountPerBlocker]. Multiple
 * sources stack additively. Mirrors the per-creature block-tax pause already used for
 * [com.wingedsheep.sdk.scripting.effects.GrantAttackBlockTaxPerCreatureTypeEffect].
 *
 * An optional [condition] gates the tax on the source permanent's state, evaluated with the
 * source permanent as "you"/source. Archangel of Tithes uses
 * [com.wingedsheep.sdk.dsl.Conditions.SourceIsAttacking] ("As long as this creature is attacking, …").
 * When null (the default) the tax is always active.
 *
 * With [attackers] set, the tax is about blocking *those* creatures: a player blocking at least one
 * of them pays for each blocking creature they control (Heat Wave — "can't block creatures you
 * control unless their controller pays 1 life for each blocking creature they control").
 *
 * @property amountPerBlocker Generic mana to pay per blocking creature.
 * @property lifePerBlocker Life to pay per blocking creature.
 * @property attackers Which blocked creatures the tax is about, relative to the source's
 *   controller; null = blocking anything.
 * @property condition Optional gate on the source's state; tax is inactive when it fails.
 */
@SerialName("BlockTax")
@Serializable
data class BlockTax(
    val amountPerBlocker: DynamicAmount = DynamicAmount.Fixed(0),
    val condition: Condition? = null,
    val lifePerBlocker: Int = 0,
    val attackers: GroupFilter? = null,
) : StaticAbility {
    override val description: String = buildString {
        if (condition != null) append("As long as ${condition.description}, ")
        append("creatures can't block ")
        if (attackers != null) append("${attackers.description.replaceFirstChar { it.lowercase() }} ")
        append("unless their controller pays ")
        append(listOfNotNull(
            "{${amountPerBlocker.description}}".takeIf { amountPerBlocker != DynamicAmount.Fixed(0) },
            "$lifePerBlocker life".takeIf { lifePerBlocker > 0 },
        ).joinToString(" and "))
        append(" for each ")
        append(when {
            attackers != null -> "blocking creature they control"
            condition != null -> "of those creatures"
            else -> "creature they control that's blocking"
        })
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newCondition = condition?.applyTextReplacement(replacer)
        val newAmount = amountPerBlocker.applyTextReplacement(replacer)
        val newAttackers = attackers?.applyTextReplacement(replacer)
        return if (newCondition === condition && newAttackers === attackers &&
            newAmount === amountPerBlocker) this
        else copy(amountPerBlocker = newAmount, condition = newCondition, attackers = newAttackers)
    }
}

/**
 * Creatures matching [filter] can attack as though they didn't have defender, as long as
 * [condition] holds (always, when it is null).
 *
 *  - Self scope (the default) — "As long as this creature has a counter on it, it can attack as
 *    though it didn't have defender." (Faithbound Judge, Shipwreck Sentry.)
 *  - Battlefield scope — "Creatures you control can attack as though they didn't have defender."
 *    (Ghalta the Immovable): `CanAttackDespiteDefender(filter = GroupFilter.AllCreaturesYouControl)`.
 *    The group filter is matched against the would-be attacker with the permanent carrying this
 *    ability as predicate source, so `youControl()` means that permanent's controller.
 *
 * Checked at attack declaration time by `DefenderBypass`, never through projection: it is a rule
 * modification (CR 702.3b's restriction lifted), not a characteristic, so the affected set is
 * re-asked each time attackers are declared. The condition is evaluated with the permanent
 * carrying this ability as source and its controller as "you".
 *
 * @property condition The condition under which the defender restriction is bypassed; null = always
 * @property filter What this ability applies to
 */
@SerialName("CanAttackDespiteDefender")
@Serializable
data class CanAttackDespiteDefender(
    val condition: Condition? = null,
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = buildString {
        if (filter.scope is Scope.Self) {
            append("can attack as though it didn't have defender")
        } else {
            append(filter.description.replaceFirstChar(Char::uppercaseChar))
            append(" can attack as though they didn't have defender")
        }
        if (condition != null) append(" as long as ${condition.description}")
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newCondition !== condition) {
            copy(filter = newFilter, condition = newCondition)
        } else {
            this
        }
    }
}

/**
 * Creatures matching [attackerFilter] can't attack the controller of this permanent — the general
 * defender-side attack restriction (CR 508.1c).
 *
 * The engine checks the *defending* player's battlefield for permanents with this ability and
 * rejects any attacker that matches the filter. The filter is evaluated with this permanent as the
 * predicate source and the defending player as "you", so `youControl()` / chosen-color / chosen-
 * subtype predicates all resolve against the restriction's own side.
 *
 * The filter carries the whole restriction, positive or negative — there is no separate
 * "…without keyword" shape:
 *  - Storm, Windrider — "Creatures with flying can't attack you":
 *    `CantBeAttackedBy(GameObjectFilter.Creature.withKeyword(Keyword.FLYING))`
 *  - Form of the Dragon — "Creatures without flying can't attack you":
 *    `CantBeAttackedBy(GameObjectFilter.Creature.withoutKeyword(Keyword.FLYING))`
 *  - Teferi's Moat — "Creatures of the chosen color without flying can't attack you":
 *    `CantBeAttackedBy(GameObjectFilter.Creature.sharingChosenColorWithSource().withoutKeyword(FLYING))`
 *
 * @property attackerFilter Which attackers are restricted.
 */
@SerialName("CantBeAttackedBy")
@Serializable
data class CantBeAttackedBy(
    val attackerFilter: com.wingedsheep.sdk.scripting.GameObjectFilter
) : StaticAbility {
    override val description: String = "${pluralAttackerSubject(attackerFilter)} can't attack you"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = attackerFilter.applyTextReplacement(replacer)
        return if (newFilter !== attackerFilter) copy(attackerFilter = newFilter) else this
    }
}

/**
 * "Each opponent must attack you or a planeswalker you control with at least one creature each
 * combat if able" (Trove of Temptation) — a requirement on the attacking *player*, not on any one
 * creature (CR 508.1d).
 *
 * Whenever an opponent of this permanent's controller declares attackers, the declaration must
 * include at least one creature attacking that controller or a planeswalker they control, as long
 * as some creature could legally do so without its controller paying a cost (CR 508.1d — a player
 * is never required to pay an attack cost to obey a requirement). Battles aren't named, so
 * attacking one never satisfies it. The requirement says nothing about *which* creature, so it
 * never makes a specific creature mandatory.
 */
@SerialName("OpponentsMustAttackYou")
@Serializable
data class OpponentsMustAttackYou(
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val anyDefender: Boolean = false,
) : StaticAbility {
    override val description: String = if (anyDefender)
        "Each opponent must attack with at least one creature each combat if able"
    else
        "Each opponent must attack you or a planeswalker you control with at least one creature each combat if able"
}

/**
 * Sentence-subject rendering of an attacker filter: "creature with flying" → "Creatures with
 * flying". This string is user-visible — it is the attack-rejection message and the label of a
 * granted static — and the clause it heads is always plural ("Creatures without flying can't
 * attack you").
 *
 * [GameObjectFilter.description] is a *singular* noun phrase whose qualifiers trail the type word
 * ("creature of the chosen color without flying"); [pluralNounPhrase][com.wingedsheep.sdk.scripting.util.pluralNounPhrase]
 * pluralizes the type word, never the trailing qualifier ("creature with flyings").
 */
private fun pluralAttackerSubject(filter: GameObjectFilter): String =
    com.wingedsheep.sdk.scripting.util.pluralNounPhrase(filter.description).replaceFirstChar { it.uppercase() }

/**
 * The source permanent can't be chosen as an attack defender while it is attached to another
 * permanent. This is checked only when attackers are declared; becoming attached after attackers
 * have already been declared does not remove the source from combat.
 */
@SerialName("CantBeAttackedWhileAttached")
@Serializable
data object CantBeAttackedWhileAttached : StaticAbility {
    override val description: String = "This permanent can't be attacked while it's attached"
}

/**
 * Cap on how many creatures may attack in a single combat.
 *
 * Unlike per-creature restrictions, this constrains the declared attacker *set*, so it is
 * enforced as a whole-declaration check rather than a per-attacker [AttackRestrictionRule].
 * It is read like the other declaration-time combat statics: conditions evaluated (so a
 * [ConditionalStaticAbility] wrapper works), face-down and ability-stripped holders ignored.
 *
 * - neither [defenders] nor [defendingPlayers] — a **global** cap (Dueling Grounds — "No more
 *   than one creature can attack each combat"): while any permanent with this ability is on the
 *   battlefield, an attack declaration with more than [maxAttackers] attackers in total,
 *   regardless of controller, is illegal.
 * - [defenders] set — a **per-defender** cap: each battlefield permanent matching [defenders]
 *   (evaluated relative to this ability's controller, against projected state) may be attacked
 *   by at most [maxAttackers] creatures in one combat; attacks on anything else are unaffected.
 *   Tomik, Orzhov Lawmage — "Planeswalkers you control have 'No more than one creature can
 *   attack this planeswalker each combat.'" — is
 *   `AttackerCountLimit(1, defenders = GroupFilter.PlaneswalkersYouControl)`.
 * - [defendingPlayers] set — a **per-player** cap: each player matching it (relative to this
 *   ability's controller) may be attacked by at most [maxAttackers] creatures in one combat.
 *   Only attacks on the player count — attacks on their planeswalkers or battles are unaffected.
 *   Mirri, Weatherlight Duelist — "As long as Mirri is tapped, no more than one creature can
 *   attack you each combat" — is `AttackerCountLimit(1, defendingPlayers = Player.You)` behind a
 *   [ConditionalStaticAbility] on `Conditions.SourceIsTapped`.
 */
@SerialName("AttackerCountLimit")
@Serializable
data class AttackerCountLimit(
    val maxAttackers: Int,
    val defenders: GroupFilter? = null,
    val defendingPlayers: Player? = null
) : StaticAbility {
    init {
        require(defenders == null || defendingPlayers == null) {
            "AttackerCountLimit caps either permanents (defenders) or players (defendingPlayers), not both"
        }
        require(defendingPlayers == null || defendingPlayers in ATTACKER_CAP_PLAYERS) {
            "AttackerCountLimit.defendingPlayers must be You, EachOpponent or Each"
        }
    }

    override val description: String
        get() {
            val creatures = "No more than $maxAttackers creature${if (maxAttackers == 1) "" else "s"}"
            return when {
                defendingPlayers != null ->
                    "$creatures can attack ${playerObjectPhrase(defendingPlayers)} each combat"
                defenders != null ->
                    "${defenders.description.replaceFirstChar { it.uppercase() }} have " +
                        "\"$creatures can attack this permanent each combat.\""
                else -> "$creatures can attack each combat"
            }
        }

    private fun playerObjectPhrase(player: Player): String = when (player) {
        Player.You -> "you"
        Player.EachOpponent -> "each of your opponents"
        Player.Each -> "each player"
        else -> player.description
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newDefenders = defenders?.applyTextReplacement(replacer)
        return if (newDefenders !== defenders) copy(defenders = newDefenders) else this
    }
}

/** The players [AttackerCountLimit.defendingPlayers] can name, relative to the cap's controller. */
private val ATTACKER_CAP_PLAYERS: Set<Player> = setOf(Player.You, Player.EachOpponent, Player.Each)

/**
 * Global cap on how many creatures may block in a single combat (Dueling Grounds —
 * "No more than one creature can block each combat").
 *
 * Constrains the *total* declared blocker set regardless of controller, so it is enforced as
 * a whole-declaration check rather than a per-blocker rule. While any permanent with this
 * ability is on the battlefield, a block declaration with more than [maxBlockers] blockers is
 * illegal.
 */
@SerialName("BlockerCountLimit")
@Serializable
data class BlockerCountLimit(
    val maxBlockers: Int
) : StaticAbility {
    override val description: String =
        "No more than $maxBlockers creature${if (maxBlockers == 1) "" else "s"} can block each combat"
}

/**
 * Creatures matching [filter] can attack as though they had haste. This rule permission
 * does not grant haste or allow activation of abilities with tap or untap symbol costs.
 * Use [ConditionalStaticAbility] for a conditional permission and `Effects.GrantStaticAbility`
 * for a duration-bound permission.
 */
@SerialName("CanAttackAsThoughHasty")
@Serializable
data class CanAttackAsThoughHasty(
    val filter: GroupFilter = GroupFilter.source(),
    val defendingPlayers: com.wingedsheep.sdk.scripting.references.Player = com.wingedsheep.sdk.scripting.references.Player.Each,
) : StaticAbility {
    override val description: String = "${filter.description} can attack as though they had haste"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Enlist (CR 702.154): each instance offers its own optional attack-declaration tap cost
 * and creates its own linked power-boost trigger. Multiple instances are independent.
 * Unlike [ExertAsItAttacks], this chooses another creature and reads its power on resolution;
 * [CantAttackUnlessPermanentCost] is a mandatory restriction, not an optional linked ability.
 */
@SerialName("Enlist")
@Serializable
data object Enlist : ProjectedStaticAbility {
    override val description: String = "Enlist"
}

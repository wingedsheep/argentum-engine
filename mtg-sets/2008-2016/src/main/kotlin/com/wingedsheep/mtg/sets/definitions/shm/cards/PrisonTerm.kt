package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Prison Term
 * {1}{W}{W}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature can't attack or block, and its activated abilities can't be activated.
 * Whenever a creature an opponent controls enters, you may attach this Aura to that creature.
 *
 * The lock is Arrest's three statics, all scoped to whatever the Aura is attached to right now, so
 * moving the Aura frees the old host and locks the newcomer in one step. The lock covers mana
 * abilities too — there is no "unless they're mana abilities" clause.
 *
 * The move is Illusory Gains' untargeted re-attach (hexproof and shroud don't stop it), behind a
 * resolution-time "you may" (`optional = true`). It only happens if the attach is legal
 * (CR 701.3b): "that creature" must still be on the battlefield and Prison Term must still be on
 * the battlefield, not be a creature, and be able to enchant it (protection from white stops it).
 * Otherwise it stays on the creature it already enchants. `AttachEquipment` is attachment-generic:
 * it detaches from the old host first.
 */
val PrisonTerm = card("Prison Term") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't attack or block, and its activated abilities can't be activated.\n" +
        "Whenever a creature an opponent controls enters, you may attach this Aura to that creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantAttack(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = CantBlock(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = PreventActivatedAbilities(
            filter = GameObjectFilter.Permanent.attachedToBySource(),
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls()).enters()
        optional = true
        effect = Effects.Pipeline {
            val thatCreature = gather(
                CardSource.BattlefieldMatching(
                    filter = GameObjectFilter.Any.withStatePredicate(StatePredicate.IsTriggeringEntity)
                )
            )
            ifNotEmpty(thatCreature) {
                run(
                    Effects.If(
                        Conditions.EntityMatches(
                            EffectTarget.Self,
                            GameObjectFilter.Any
                                .onBattlefield()
                                .notCreature()
                                .couldAttachTo(EffectTarget.TriggeringEntity)
                        ),
                        Effects.AttachEquipment(thatCreature.asTarget)
                    )
                )
            }
        }
        description = "Whenever a creature an opponent controls enters, you may attach Prison Term to that creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "18"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "Clear out the cell. Bring in the next prisoner."
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5ceb21d-6b51-4634-a2cf-13ef8f559287.jpg?1783942766"
        ruling(
            "2008-05-01",
            "The last ability works only if Prison Term is already on the battlefield. You may move it " +
                "from the creature it's currently enchanting onto the new creature."
        )
        ruling(
            "2016-06-08",
            "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some " +
                "keywords are activated abilities and will have colons in their reminder text."
        )
    }
}

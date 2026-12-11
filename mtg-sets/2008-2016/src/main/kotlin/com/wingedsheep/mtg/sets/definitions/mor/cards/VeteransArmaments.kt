package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/** "it gets +1/+1 until end of turn for each attacking creature" — every attacking creature on the
 *  battlefield, whoever controls it, counted when the trigger resolves. */
private val attackingCreatures = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count()
private val pumpPerAttacker = Effects.ModifyStats(attackingCreatures, attackingCreatures, EffectTarget.Self)

/**
 * Veteran's Armaments — Morningtide #146
 * {2} · Kindred Artifact — Soldier Equipment
 *
 * Equipped creature has "Whenever this creature attacks or blocks, it gets +1/+1 until end of turn
 * for each attacking creature."
 * Whenever a Soldier creature enters, you may attach this Equipment to it.
 * Equip {2}
 *
 * The quoted ability is granted to the host (CR 113.7), so [EffectTarget.Self] inside it is the
 * equipped creature. "Attacks or blocks" is the Contaminated Bond idiom: two [GrantTriggeredAbility]
 * statics, one per trigger condition. The count is all attacking creatures, so on a block it counts
 * the opponent's attackers.
 */
val VeteransArmaments = card("Veteran's Armaments") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Kindred Artifact — Soldier Equipment"
    oracleText = "Equipped creature has \"Whenever this creature attacks or blocks, it gets +1/+1 until " +
        "end of turn for each attacking creature.\"\n" +
        "Whenever a Soldier creature enters, you may attach this Equipment to it.\n" +
        "Equip {2}"

    // "Whenever this creature attacks ..."
    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.attacks(),
                effect = pumpPerAttacker,
                descriptionOverride = "Whenever this creature attacks, it gets +1/+1 until end of turn " +
                    "for each attacking creature."
            ),
            filter = Filters.EquippedCreature
        )
    }

    // "... or blocks, it gets +1/+1 until end of turn for each attacking creature."
    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.blocks(),
                effect = pumpPerAttacker,
                descriptionOverride = "Whenever this creature blocks, it gets +1/+1 until end of turn " +
                    "for each attacking creature."
            ),
            filter = Filters.EquippedCreature
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withSubtype("Soldier")).enters()
        effect = Effects.May(Effects.AttachEquipment(EffectTarget.TriggeringEntity))
        description = "Whenever a Soldier creature enters, you may attach this Equipment to it."
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "146"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6d0beb9-3381-423f-b54e-5490b892630a.jpg?1783942774"
        ruling(
            "2008-04-01",
            "Each of these Equipment has a triggered ability that says \"Whenever a [creature type] creature " +
                "enters, you may attach [this Equipment] to it.\" This triggers whenever any creature of the " +
                "specified creature type enters, no matter who controls it. You may attach your Equipment to " +
                "another player's creature this way, even though you can't do so with the equip ability."
        )
        ruling(
            "2008-04-01",
            "If you attach an Equipment you control to another player's creature, you retain control of the " +
                "Equipment, but you don't control the creature. Only you can activate the Equipment's equip " +
                "ability, and if the Equipment's ability triggers again, you choose whether to move the Equipment. " +
                "Only the creature's controller can activate any activated abilities the Equipment grants to the " +
                "creature, and \"you\" in any abilities granted to the creature refers to that player."
        )
    }
}

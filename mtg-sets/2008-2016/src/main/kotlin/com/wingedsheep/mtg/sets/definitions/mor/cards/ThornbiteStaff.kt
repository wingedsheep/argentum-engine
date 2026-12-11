package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Thornbite Staff — Morningtide #145
 * {2} · Kindred Artifact — Shaman Equipment
 *
 * Equipped creature has "{2}, {T}: This creature deals 1 damage to any target" and "Whenever a
 * creature dies, untap this creature."
 * Whenever a Shaman creature enters, you may attach this Equipment to it.
 * Equip {4}
 *
 * Both quoted abilities are granted to the host (CR 113.7), so [EffectTarget.Self] inside them is the
 * equipped creature: the {T} taps it, it is the damage source, and the death trigger untaps *it* (not
 * the Staff). Pinging a 1/1 to death therefore readies the creature to ping again.
 */
val ThornbiteStaff = card("Thornbite Staff") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Kindred Artifact — Shaman Equipment"
    oracleText = "Equipped creature has \"{2}, {T}: This creature deals 1 damage to any target\" and " +
        "\"Whenever a creature dies, untap this creature.\"\n" +
        "Whenever a Shaman creature enters, you may attach this Equipment to it.\n" +
        "Equip {4}"

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
                val anyTarget = target(Targets.Any)
                effect = Effects.DealDamage(
                    amount = 1,
                    target = anyTarget,
                    damageSource = EffectTarget.Self
                )
            }
        )
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.a(GameObjectFilter.Creature).dies(),
                effect = Effects.Untap(EffectTarget.Self),
                descriptionOverride = "Whenever a creature dies, untap this creature."
            ),
            filter = Filters.EquippedCreature
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withSubtype("Shaman")).enters()
        effect = Effects.May(Effects.AttachEquipment(EffectTarget.TriggeringEntity))
        description = "Whenever a Shaman creature enters, you may attach this Equipment to it."
    }

    equipAbility("{4}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "145"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1ab3225-64a9-411e-b22b-1869e958b8e5.jpg?1783942774"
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

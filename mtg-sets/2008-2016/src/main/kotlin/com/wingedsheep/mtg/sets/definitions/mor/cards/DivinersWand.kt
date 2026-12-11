package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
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
 * Diviner's Wand — Morningtide #142
 * {3} · Kindred Artifact — Wizard Equipment
 *
 * Equipped creature has "Whenever you draw a card, this creature gets +1/+1 and gains flying until
 * end of turn" and "{4}: Draw a card."
 * Whenever a Wizard creature enters, you may attach this Equipment to it.
 * Equip {3}
 *
 * Both quoted abilities are granted to the host (CR 113.7), so "you" in them is the equipped
 * creature's controller — if the Wand rides an opponent's Wizard, that opponent's draws pump it and
 * only that opponent can activate the {4} draw (ruling). [EffectTarget.Self] inside the granted
 * trigger is the host creature.
 */
val DivinersWand = card("Diviner's Wand") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Kindred Artifact — Wizard Equipment"
    oracleText = "Equipped creature has \"Whenever you draw a card, this creature gets +1/+1 and gains " +
        "flying until end of turn\" and \"{4}: Draw a card.\"\n" +
        "Whenever a Wizard creature enters, you may attach this Equipment to it.\n" +
        "Equip {3}"

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.you.draws(),
                effect = Effects.ModifyStats(1, 1, EffectTarget.Self) then
                    Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self),
                descriptionOverride = "Whenever you draw a card, this creature gets +1/+1 and gains " +
                    "flying until end of turn."
            ),
            filter = Filters.EquippedCreature
        )
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Mana("{4}")
                effect = Effects.DrawCards(1)
            }
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withSubtype("Wizard")).enters()
        effect = Effects.May(Effects.AttachEquipment(EffectTarget.TriggeringEntity))
        description = "Whenever a Wizard creature enters, you may attach this Equipment to it."
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "142"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/277eed87-6b78-456d-91fb-774c72b3ae8c.jpg?1783942775"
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

package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheRani = card("The Rani") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Time Lord Scientist"
    power = 3
    toughness = 4
    oracleText = "Whenever The Rani enters or attacks, create a red Aura enchantment token named Mark of the Rani " +
        "attached to another target creature. That token has enchant creature and \"Enchanted creature gets " +
        "+2/+2 and is goaded.\"\n" +
        "Whenever a goaded creature deals combat damage to one of your opponents, investigate."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val t = target(TargetFilter.Creature.other())
        effect = Effects.CreateAuraToken("Mark of the Rani", t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.goaded()).dealsCombatDamage(Recipient.Opponent)
        effect = Effects.Investigate()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "149"
        artist = "Borja Pindado"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01b44c52-b3a3-4954-adcc-53b79921ea24.jpg?1783914627"
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
    }
}

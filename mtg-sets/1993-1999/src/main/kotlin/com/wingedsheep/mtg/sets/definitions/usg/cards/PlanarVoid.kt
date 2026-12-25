package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PlanarVoid = card("Planar Void") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever another card is put into a graveyard from anywhere, exile that card."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Any.nontoken()).changesZone(to = Zone.GRAVEYARD)
        effect = Effects.Exile(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "149"
        artist = "Andrew Goldhawk"
        flavorText = "\"Planeswalking isn't about walking. It's about falling and screaming.\"\n—Xantcha, Phyrexian outcast"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b035c718-ac11-4c97-a9bb-0cd88dc71904.jpg?1783946340"
        ruling("2008-05-01", "It will not trigger on itself going to the graveyard, or on any other cards going to the graveyard at the same time. This means that neither itself nor other cards put into the graveyard at the same time as it will get exiled.")
        ruling("2004-10-04", "If spell is used to destroy Planar Void, it goes to the graveyard, then the spell goes to the graveyard. The spell is not exiled, as Planar Void was not on the battlefield when it was put into the graveyard.")
        ruling("2004-10-04", "The card does go to the graveyard before it is exiled, so other triggered abilities will trigger on the card going to the graveyard.")
    }
}

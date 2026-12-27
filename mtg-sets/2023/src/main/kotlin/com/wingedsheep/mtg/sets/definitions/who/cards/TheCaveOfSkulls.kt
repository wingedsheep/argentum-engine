package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.scavengeAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TheCaveOfSkulls = card("The Cave of Skulls") {
    colorIdentity = ""
    typeLine = "Plane — Earth"
    oracleText = "Each creature card in your graveyard has scavenge. The scavenge cost is equal to its mana cost. (Exile a creature card from your graveyard and pay its mana cost: Put a number of +1/+1 counters equal to that card's power on target creature. Scavenge only as a sorcery.)\nWhenever chaos ensues, create two 1/1 white Warrior creature tokens."

    staticAbility {
        ability = GrantActivatedAbility(
            scavengeAbility(),
            GroupFilter(GameObjectFilter.Creature.ownedByYou()),
            recipientZone = Zone.GRAVEYARD,
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.CreateToken(1, 1, setOf(Color.WHITE), setOf("Warrior"), count = 2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "573"
        artist = "Nino Is"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74560139-0870-4184-887b-72d67c57b6ed.jpg?1783914483"
    }
}

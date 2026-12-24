package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LavaHounds = card("Lava Hounds") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dog"
    power = 4
    toughness = 4
    oracleText = "Haste\n" +
        "When this creature enters, it deals 4 damage to you."

    keywords(Keyword.HASTE)
    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DealDamage(4, EffectTarget.PlayerRef(Player.You))
        description = "When this creature enters, it deals 4 damage to you."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "109"
        artist = "Steve White"
        flavorText = "What cats bury, dogs eat.\n—Urborg aphorism"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/896dcaf0-3e52-4189-990f-cabab40ffbd1.jpg?1783946725"
    }
}

package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SpendManaAsColor
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val NathanDrakeTreasureHunter = card("Nathan Drake, Treasure Hunter") {
    manaCost = "{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Rogue"
    power = 3
    toughness = 2
    oracleText = "First strike\n" +
        "You may spend mana as though it were mana of any color to cast spells you don't own or to activate abilities of permanents you control but don't own.\n" +
        "Whenever Nathan Drake attacks, exile the top card of each player's library. You may cast a spell from among those cards."

    keywords(Keyword.FIRST_STRIKE)

    staticAbility {
        ability = SpendManaAsColor(fromColor = null, toColor = null, unownedOnly = true)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(count = 1, player = Player.Each))
            exile(cards)
            val spell = chooseSpell(cards, prompt = "Choose a spell to cast, paying its costs")
            run(Effects.CastFromCollection(spell))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2216"
        artist = "Piotr Dura"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1bb5f991-4d05-48b2-ac8d-81fd9ef7f4bb.jpg?1783905127"
    }
}

package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AuroraPhoenix = card("Aurora Phoenix") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phoenix"
    power = 5
    toughness = 3
    oracleText = "Flying\n" +
        "Cascade (When you cast this spell, exile cards from the top of your library until you exile a " +
        "nonland card that costs less. You may cast it without paying its mana cost. Put the exiled cards " +
        "on the bottom in a random order.)\n" +
        "Whenever you cast a spell with cascade, return this card from your graveyard to your hand."

    keywords(Keyword.FLYING, Keyword.CASCADE)

    // Cascade: the cast trigger the keyword abbreviates (CR 702.85a).
    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Cascade
        description = "Cascade"
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withKeyword(Keyword.CASCADE))
        triggerZone = Zone.GRAVEYARD
        effect = Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "161"
        artist = "Caio Monteiro"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/3841b5f9-f9a3-433d-bcdc-f2aa5c783b6d.jpg?1783928821"
        ruling("2020-11-10", "The cascade ability of the spell you cast and Aurora Phoenix's return ability can be put on the stack in either order. If you return Aurora Phoenix to your hand first, you do so before exiling any cards for the cascade ability. If the cascade ability resolves first, the spell you cast because of that cascade ability will resolve before you return Aurora Phoenix to your hand. Either way, this all happens before the original spell with cascade resolves.")
        ruling("2020-11-10", "Aurora Phoenix's last ability triggers only if it's in your graveyard immediately after you finish casting the spell with cascade.")
        ruling("2020-11-10", "An ability that triggers when a player casts a spell resolves before the spell that caused it to trigger. It resolves even if that spell is countered.")
        ruling("2021-06-18", "You exile the cards face up. All players will be able to see them.")
        ruling("2021-06-18", "Cascade triggers when you cast the spell, meaning that it resolves before that spell. If you end up casting the exiled card, it will go on the stack above the spell with cascade.")
        ruling("2021-06-18", "The mana value of a split card is determined by the combined mana cost of its two halves. If cascade allows you to cast a split card, you may cast either half but not both halves.")
        ruling("2021-06-18", "If you cast a card \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast the card.")
        ruling("2021-06-18", "Due to a 2021 rules change to cascade, not only do you stop exiling cards if you exile a nonland card with lesser mana value than the spell with cascade, but the resulting spell you cast must also have lesser mana value. Previously, in cases where a card's mana value differed from the resulting spell, such as with some modal double-faced cards or cards with an Adventure, you could cast a spell with a higher mana value than the exiled card.")
        ruling("2021-06-18", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2021-06-18", "When the cascade ability resolves, you must exile cards. The only optional part of the ability is whether or not you cast the last card exiled.")
        ruling("2021-06-18", "If a spell with cascade is countered, the cascade ability will still resolve normally.")
        ruling("2021-06-18", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
    }
}

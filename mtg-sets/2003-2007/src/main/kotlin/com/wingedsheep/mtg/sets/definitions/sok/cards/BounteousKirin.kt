package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val BounteousKirin = card("Bounteous Kirin") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Kirin Spirit"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever you cast a Spirit or Arcane spell, you may gain life equal to that spell's mana value."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        optional = true
        effect = Effects.GainLife(DynamicAmounts.triggeringSpellManaValue())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "123"
        artist = "Shishizaru"
        flavorText = "Even the most benevolent and life-giving of kami joined the war against the mortal world, but only with heavy and sorrowful hearts."
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d7fe65e-81b1-4e69-913a-25fc99d96d81.jpg?1783944141"
        ruling("2005-06-01", "If the Spirit or Arcane spell has {X} in the mana cost, then you use the value of {X} on the stack. For example, Shining Shoal costs {X}{W}{W}. If you choose X = 2, then Shining Shoal’s mana value is 4. Shining Shoal also has an ability that says “You may exile a white card with mana value X from your hand rather than pay Shining Shoal’s mana cost”; if you choose to pay the alternative cost and exile a card with mana value 2, then X is 2 while Shining Shoal is on the stack and its mana value is 4.")
    }
}

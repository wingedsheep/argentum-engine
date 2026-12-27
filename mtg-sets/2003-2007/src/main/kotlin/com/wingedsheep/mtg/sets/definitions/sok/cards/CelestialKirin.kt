package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CelestialKirin = card("Celestial Kirin") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Kirin Spirit"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever you cast a Spirit or Arcane spell, destroy all permanents with that spell's mana value."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Effects.DestroyAll(
            GameObjectFilter.Permanent.manaValueEqualsDynamic(DynamicAmounts.triggeringSpellManaValue())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Adam Rex"
        flavorText = "All bow at its visitation—some in awe, some in honor, some in fear."
        imageUri = "https://cards.scryfall.io/normal/front/0/0/003e99a0-2caa-407b-be40-92ec17836eb3.jpg?1783944174"
        ruling("2005-06-01", "If the Spirit or Arcane spell has {X} in the mana cost, then you use the value of {X} on the stack. For example, Shining Shoal costs {X}{W}{W}. If you choose X = 2, then Shining Shoal’s mana value is 4. Shining Shoal also has an ability that says “You may exile a white card with mana value X from your hand rather than pay Shining Shoal’s mana cost”; if you choose to pay the alternative cost and exile a card with mana value 2, then X is 2 while Shining Shoal is on the stack and its mana value is 4.")
    }
}

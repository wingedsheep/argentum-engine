package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val InfernalKirin = card("Infernal Kirin") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Kirin Spirit"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever you cast a Spirit or Arcane spell, target player reveals their hand and discards all cards with that spell's mana value."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        val player = target(Targets.Player)
        effect = Effects.RevealHand(player) then Effects.Pipeline {
            val matches = gather(
                Zone.HAND, player.asPlayer,
                GameObjectFilter.Any.manaValueEqualsDynamic(DynamicAmounts.triggeringSpellManaValue())
            )
            discard(matches, player.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Carl Critchlow"
        flavorText = "The kirin bellowed—an echoing, twisted parody of its once-inspirational call."
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c79e7a4c-e0e7-42ac-b125-1db2f3d9325c.jpg?1783944155"
        ruling("2005-06-01", "If the Spirit or Arcane spell has {X} in the mana cost, then you use the value of {X} on the stack. For example, Shining Shoal costs {X}{W}{W}. If you choose X = 2, then Shining Shoal's mana value is 4. Shining Shoal also has an ability that says \"You may exile a white card with mana value X from your hand rather than pay Shining Shoal's mana cost\"; if you choose to pay the alternative cost and exile a card with mana value 2, then X is 2 while Shining Shoal is on the stack and its mana value is 4.")
    }
}

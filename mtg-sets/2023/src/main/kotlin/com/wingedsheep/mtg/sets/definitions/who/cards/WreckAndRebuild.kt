package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WreckAndRebuild = card("Wreck and Rebuild") {
    manaCost = "{1}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Destroy target artifact or enchantment.\n" +
        "• Mill five cards, then you may put a land card from your graveyard onto the battlefield tapped.\n" +
        "Flashback {3}{R}{G}"

    spell {
        modal(chooseCount = 1) {
            mode("Destroy target artifact or enchantment") {
                val t = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Enchantment))
                effect = Effects.Destroy(t)
            }
            mode("Mill five and return a land tapped") {
                effect = Patterns.Library.mill(5) then Effects.Pipeline {
                    val lands = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Land)
                    move(chooseUpTo(1, lands), CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped))
                }
            }
        }
    }

    keywordAbility(KeywordAbility.flashback("{3}{R}{G}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "169"
        artist = "Pablo Mendoza"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44e7d2ca-3fa9-4cb2-adc2-dae4e161f186.jpg?1783914619"
        ruling("2023-10-13", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
        ruling("2023-10-13", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2023-10-13", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2023-10-13", "\"Flashback [cost]\" means \"You may cast this card from your graveyard by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
        ruling("2023-10-13", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2023-10-13", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
    }
}

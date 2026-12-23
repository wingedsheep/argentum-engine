package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val MagusOfTheBalance = card("Magus of the Balance") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "{4}{W}, {T}, Sacrifice this creature: Each player chooses a number of lands they control equal to " +
        "the number of lands controlled by the player who controls the fewest, then sacrifices the rest. " +
        "Players discard cards and sacrifice creatures the same way."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}{W}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.Pipeline {
            eachPlayerKeepsAndSacrificesRest(DynamicAmounts.fewestControlledBySinglePlayer(GameObjectFilter.Land), GameObjectFilter.Land)
            val discards = collectFrom(Player.ActivePlayerFirst) {
                chooseExactlySplit(
                    DynamicAmounts.leastAmongPlayers(DynamicAmounts.cardsInYourHand()),
                    from = gather(Zone.HAND),
                    selectedLabel = "Keep",
                    remainderLabel = "Discard",
                    prompt = "Choose cards to keep. Discard the rest.",
                ).remainder
            }
            discard(discards)
            eachPlayerKeepsAndSacrificesRest(DynamicAmounts.fewestControlledBySinglePlayer(GameObjectFilter.Creature), GameObjectFilter.Creature)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d90b230d-7d73-4066-87cc-f8f26b09d10e.jpg?1783934343"
        ruling("2018-07-13", "Players can't take actions once Magus of the Balance's ability begins to resolve until it's done resolving. If any abilities trigger during this process, they're put onto the stack after it's done resolving.")
        ruling("2018-07-13", "When Magus of the Balance's ability resolves, first the player whose turn it is chooses an appropriate number of lands they control (which may be zero if that player doesn't control more lands than the player who controls the fewest). Then each other player in turn order does the same, knowing choices made by previous players. Finally, all of the chosen lands are sacrificed simultaneously. Players repeat this process for cards in hand and creatures they control, except while choosing cards in hand, players won't know the identity of cards chosen by the previous players.")
        ruling("2018-07-13", "If a player has zero cards in hand, controls no lands, or controls no creatures, other players will have to discard their entire hand, sacrifice all of their lands, or sacrifice all of their creatures, as appropriate.")
    }
}

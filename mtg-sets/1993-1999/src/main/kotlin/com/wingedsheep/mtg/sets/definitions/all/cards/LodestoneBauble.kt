package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val LodestoneBauble = card("Lodestone Bauble") {
    manaCost = "{0}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{1}, {T}, Sacrifice this artifact: Put up to four target basic land cards from a player's " +
        "graveyard on top of their library in any order. That player draws a card at the beginning of the " +
        "next turn's upkeep."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.SacrificeSelf)
        targets(TargetFilter(GameObjectFilter.BasicLand, Zone.GRAVEYARD), count = 4, minCount = 0, sameOwner = true)

        fun drawNextTurn(player: Player) = Effects.Pipeline {
            val recipient = storePlayer(player)
            run(Effects.CreateDelayedTrigger(
                step = Step.UPKEEP,
                timing = DelayedTriggerTiming.NEXT_TURN,
                effect = Effects.DrawCards(1, recipient.asTarget)
            ))
        }

        effect = Effects.Pipeline {
            val cards = gather(CardSource.ChosenTargets)
            ifNotEmpty(cards) {
                val owner = Player.OwnerOf("those cards", cards.asTarget)
                run(drawNextTurn(owner))
                toLibraryTop(cards, owner)
            } orElse {
                run(Effects.May(
                    drawNextTurn(Player.You),
                    otherwise = Effects.ChooseOpponent("Choose who will draw a card") then drawNextTurn(Player.ChosenOpponent),
                    prompt = "Choose yourself to draw a card next upkeep?"
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "122"
        artist = "Douglas Shuler"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84d88a33-3990-4044-a5fe-4123d5781f18.jpg?1783947163"
        ruling("2008-10-01", "“Up to four” means zero, one, two, three, or four. If you choose zero targets, you still choose a player. That player will draw a card at the beginning of the next turn’s upkeep.")
    }
}

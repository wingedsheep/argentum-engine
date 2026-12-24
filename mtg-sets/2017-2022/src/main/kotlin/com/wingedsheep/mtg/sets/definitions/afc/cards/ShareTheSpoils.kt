package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val ShareTheSpoils = card("Share the Spoils") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters and whenever an opponent loses the game, exile the top card of each " +
        "player's library.\n" +
        "During each player's turn, that player may play a land or cast a spell from among cards exiled " +
        "with this enchantment, and they may spend mana as though it were mana of any color to cast that " +
        "spell. When they do, exile the top card of their library."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            forEachPlayer(Player.Each) {
                val top = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), Player.You))
                exile(top, linkToSource = true)
            }
        }
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.losesGame()
        effect = Effects.Pipeline {
            forEachPlayer(Player.Each) {
                val top = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), Player.You))
                exile(top, linkToSource = true)
            }
        }
    }

    staticAbility {
        ability = GrantMayCastFromLinkedExile(
            filter = GameObjectFilter.Any, eachActivePlayer = true, oncePerTurn = true, withAnyManaColor = true,
            onPlayRider = Effects.Pipeline {
                val next = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), Player.TriggeringPlayer))
                exile(next, owner = Player.TriggeringPlayer, linkToSource = true)
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Sidharth Chaturvedi"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e35d719-8766-47dc-8c0d-8e2b37b907a8.jpg?1783926244"
        ruling("2021-07-23", "Playing a card this way follows all the normal timing rules for that card. For example, if you play a land this way, you may do so only during your main phase while the stack is empty and only if you havem't yet played a land (unless another effect allows you to play additional lands).")
        ruling("2021-07-23", "Once Share the Spoils leaves the battlefield, players may no longer play the exiled cards. If Share the Spoils is destroyed and somehow returns to the battlefield, it's a new object with no memory of the previously exiled cards.")
        ruling("2021-07-23", "Once a player plays a land or casts a spell from among the exiled cards, they can't play any more of those cards that turn. That is, it's one land or one spell, not one of each.")
        ruling("2021-07-23", "If you control an opponent's Share the Spoils and that player loses the game, Share the Spoils leaves the game with them and the first ability won't trigger.")
    }
}

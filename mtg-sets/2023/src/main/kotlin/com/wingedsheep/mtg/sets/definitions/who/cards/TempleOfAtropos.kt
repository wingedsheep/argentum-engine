package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TempleOfAtropos = card("Temple of Atropos") {
    colorIdentity = ""
    typeLine = "Plane — Time"
    oracleText = "At the beginning of each of your postcombat main phases, there is an additional beginning phase after this phase. (The beginning phase includes the untap, upkeep, and draw steps.)\nWhen chaos ensues, reverse the game's turn order. Then planeswalk. (For example, if play had proceeded clockwise around the table, it now goes counterclockwise.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.POSTCOMBAT_MAIN)
        effect = Effects.AddBeginningPhase
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.ReverseTurnOrder then VariantEffects.planeswalk()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "602"
        artist = "Daniel Correia"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75481e04-ab27-4fdd-b789-4a53ffc92430.jpg?1783914450"
        ruling("2023-10-13", "If multiple phases are added to the same point in your turn, the most recently created phase happens first. For example, say the current plane is Temple of Atropos and its ability triggers during your postcombat main phase. Later during that same main phase, another effect gives you an additional combat phase after this main phase. The additional combat will happen first, followed by the additional beginning phase.")
        ruling("2023-10-13", "The effect of the chaos ability reverses the turn order for players established at the beginning of the game. While the order is reversed, anything that cares about this order (such as determining in what order choices are made) will use the new order.")
        ruling("2023-10-13", "If the turn order is reversed during an extra turn, the next non-extra turn will be taken by the next player in turn order from the last player who took a non-extra turn. The order of any pending extra turns isn't affected.")
        ruling("2023-10-13", "After the additional beginning phase, the game proceeds to the ending phase (unless something has added even more phases; see below).")
        ruling("2023-10-13", "If you somehow have more than two main phases in a turn, each main phase other than the first one is a postcombat main phase, and Temple of Atropos's ability triggers at the beginning of each of them.")
        ruling("2023-10-13", "Even if you don't attack with any creatures during combat, you'll still get a postcombat main phase and Temple of Atropos's ability will still trigger.")
        ruling("2023-10-13", "If the turn order is reversed during a two-player game, or during a multiplayer game that only has two players left, it has no noticeable effect on the game.")
        ruling("2023-10-13", "The additional beginning phase all happens during the current turn. Any effects that last \"until your next turn\" or similar won't expire just because you'll go through an additional beginning phase.")
        ruling("2023-10-13", "Reversing the turn order has no effect on the order of steps and phases in each turn. Those steps and phases still happen normally (along with the additional beginning phase).")
        ruling("2023-10-13", "The additional beginning phase will be a lot like your normal beginning phase. During the untap step, permanents will phase in or out as appropriate and you'll untap your tapped permanents. Anything that triggers \"at the beginning of your upkeep\" or similar will trigger during the upkeep step, and you'll eventually draw a card for your draw step.")
        ruling("2023-10-13", "If the game's turn order is reversed again, it will return to the default order used at the beginning of the game.")
    }
}

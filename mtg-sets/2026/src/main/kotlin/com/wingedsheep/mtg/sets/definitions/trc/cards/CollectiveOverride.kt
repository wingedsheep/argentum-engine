package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val CollectiveOverride = card("Collective Override") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Instant"
    oracleText = "Choose one. If you control a commander as you cast this spell, you may choose both instead.\n" +
        "• Create a 1/1 colorless Borg artifact creature token for each attacking creature.\n" +
        "• Draw a card for each attacking creature."

    spell {
        modal(chooseCount = 2, minChooseCount = 1,
            dynamicChooseCount = DynamicAmounts.conditional(Conditions.YouControlACommander, 2, 1)
        ) {
            mode("Create a Borg for each attacking creature") {
                effect = Effects.CreateToken(
                    power = 1, toughness = 1, count = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count(),
                    creatureTypes = setOf("Borg"),
                    artifactToken = true,
                    imageUri = "https://cards.scryfall.io/normal/front/6/6/662d060a-719c-42bf-8bee-cf602a045ff0.jpg?1793364924"
                )
            }
            mode("Draw a card for each attacking creature") {
                effect = Effects.DrawCards(DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count())
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90"
        artist = "Pierre Loyvet"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a16b9be3-5c17-4f63-9355-8fec2ce803e1.jpg?1793020985"
        ruling("2026-10-07", "The commander you control doesn't have to be your commander.")
        ruling("2026-10-07", "Whether or not you control a commander is determined only once, as you choose the modes for this spell. If you somehow lose control of that commander before you finish casting the spell (perhaps because you sacrifice it to activate a mana ability), it won't change the number of modes chosen.")
        ruling("2026-10-07", "Once you've announced that you're casting this spell, players can't take any actions until you've finished doing so. Notably, opponents can't try to remove the commander you control to change how many modes you may choose.")
    }
}

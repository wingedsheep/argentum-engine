package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Krosa = card("Krosa") {
    colorIdentity = "WUBRG"
    typeLine = "Plane — Dominaria"
    oracleText = "All creatures get +2/+2.\nWhenever chaos ensues, you may add {W}{U}{B}{R}{G}."

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter.AllCreatures)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.May(
            Effects.AddMana(Color.WHITE) then Effects.AddMana(Color.BLUE) then Effects.AddMana(Color.BLACK) then
                Effects.AddMana(Color.RED) then Effects.AddMana(Color.GREEN)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "150"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/8/6/86b5e553-c871-4750-a839-82b7581c5a2d.jpg?1783917215"
        ruling("2009-10-01", "If an ability of a plane refers to \"you,\" it's referring to whoever the plane's controller is at the time, not to the player that started the game with that plane card in their deck. Many abilities of plane cards affect all players, while many others affect only the planar controller, so read each ability carefully.")
        ruling("2009-10-01", "A plane card is treated as if its text box included \"When you roll {PW}, put this card on the bottom of its owner's planar deck face down, then move the top card of your planar deck off that planar deck and turn it face up.\" This is called the \"planeswalking ability.\"")
        ruling("2009-10-01", "The controller of a face-up plane card is the player designated as the \"planar controller.\" Normally, the planar controller is whoever the active player is. However, if the current planar controller would leave the game, instead the next player in turn order that wouldn't leave the game becomes the planar controller, then the old planar controller leaves the game. The new planar controller retains that designation until they leave the game or a different player becomes the active player, whichever comes first.")
        ruling("2009-10-01", "A face-up plane card that's turned face down becomes a new object with no relation to its previous existence. In particular, it loses all counters it may have had.")
    }
}

package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AttackedDefenders
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player

val CunningRhetoric = card("Cunning Rhetoric") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent attacks you and/or one or more planeswalkers you control, exile the top card " +
        "of that player's library. You may play that card for as long as it remains exiled, and you may " +
        "spend mana as though it were mana of any color to cast it."

    triggeredAbility {
        trigger = Triggers.you.isAttacked(defenders = AttackedDefenders.YOU_AND_PLANESWALKERS_YOU_CONTROL)
        effect = Effects.Pipeline {
            val stolen = gather(CardSource.TopOfLibrary(1, Player.TriggeringPlayer))
            exile(stolen, owner = Player.TriggeringPlayer)
            run(Effects.GrantMayPlayFromExile(stolen, MayPlayExpiry.Permanent, withAnyManaColor = true))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Chris Rallis"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/356d9d36-cf03-41f2-abfa-eb45176ce18d.jpg?1783927598"
        ruling("2021-04-16", "You'll still pay all costs for a spell cast this way, including additional costs. You may also pay alternative costs if any are available.")
        ruling("2021-04-16", "You must follow the normal timing permissions and restrictions for the exiled card. If it's a land, you can't play it unless you have land plays available.")
        ruling("2021-04-16", "If you play a card this way, it leaves exile and becomes a new object. If it returns to exile later in the turn, you can't play it again.")
    }
}

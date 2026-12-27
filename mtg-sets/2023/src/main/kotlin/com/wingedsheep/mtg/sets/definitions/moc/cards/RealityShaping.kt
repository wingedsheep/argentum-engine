package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val RealityShaping = card("Reality Shaping") {
    colorIdentity = ""
    typeLine = "Phenomenon"
    oracleText = "When you encounter Reality Shaping, starting with you, each player may put a permanent card from their hand onto the battlefield. (Then planeswalk away from this phenomenon.)"

    triggeredAbility {
        trigger = VariantTriggers.encounter()
        effect = Effects.ForEachPlayer(Player.EachStartingWithYou, Effects.May(Patterns.Hand.putFromHand(GameObjectFilter.Permanent)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "155"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/203c69fe-2ca5-45b2-9be8-e0443733c821.jpg?1783917210"
        ruling("2012-06-01", "This process is not repeated. Go around the table only once.")
        ruling("2012-06-01", "Each player will know what permanent cards were put onto the battlefield earlier in the ability's resolution.")
        ruling("2012-06-01", "First, you may put a permanent card onto the battlefield, then each other player in turn order may do the same. Cards such as Sakashima's Student that can enter as a copy of another creature could copy a creature put onto the battlefield earlier in the resolution of the ability.")
        ruling("2012-06-01", "After all permanents are put onto the battlefield and you planeswalk away from Reality Shaping, any abilities that triggered from those permanents entering will be put onto the stack. You'll put all of your triggered abilities on the stack in any order, then each other player in turn order will do the same. (The last ability put on the stack will be the first one that resolves.)")
    }
}

package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArdennIntrepidArchaeologist = card("Ardenn, Intrepid Archaeologist") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Kor Scout"
    power = 2
    toughness = 2
    oracleText = "At the beginning of combat on your turn, you may attach any number of Auras and Equipment you " +
        "control to target permanent or player.\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywordAbility(KeywordAbility.partner())

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(Targets.PermanentOrPlayer)
        effect = Effects.Pipeline {
            val attachments = gather(
                filter = GameObjectFilter.Permanent.withAnySubtype("Aura", "Equipment").couldAttachTo(t),
                player = Player.You,
            )
            val chosen = chooseAnyNumber(attachments, prompt = "Choose Auras and Equipment to attach")
            run(Effects.ForEachInCollection(chosen, Effects.AttachTargetEquipmentToCreature(EffectTarget.IterationEntity, t)))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "10"
        artist = "Jason Rainville"
        flavorText = "\"With the right tools, even the sky is within reach.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/2/728b802c-969b-4865-b7a0-871c585d097a.jpg?1783928890"
        ruling("2020-11-10", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2020-11-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2020-11-10", "You choose which Auras and Equipment to move as Ardenn's ability resolves. Players can't take actions between the time you choose what to move and the time they're attached to the target permanent or player.")
        ruling("2020-11-10", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Falthis and Kediss are your commanders, your deck may contain cards with black and/or red in their color identity, but not cards with green, white, or blue.")
        ruling("2020-11-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2020-11-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2020-11-10", "Other players and permanents controlled by other players can be targeted by Ardenn's ability. This can cause Equipment under your control to be attached to a creature an opponent controls. Auras and Equipment that say \"you\" still refer to you, as you still control them. Ardenn's ability can't cause an Aura or Equipment to be attached to something it couldn't be attached to.")
        ruling("2020-11-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
        ruling("2020-11-10", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
    }
}

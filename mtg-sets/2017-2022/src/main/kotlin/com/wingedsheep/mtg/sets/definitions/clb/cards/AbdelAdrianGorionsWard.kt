package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AbdelAdrianGorionsWard = card("Abdel Adrian, Gorion's Ward") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Warrior"
    power = 4
    toughness = 4
    oracleText = "When Abdel Adrian enters, exile any number of other nonland permanents you control until Abdel " +
        "Adrian leaves the battlefield. Create a 1/1 white Soldier creature token for each permanent " +
        "exiled this way.\n" +
        "Choose a Background (You can have a Background as a second commander.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.If(Conditions.SourceInZone(Zone.BATTLEFIELD), Effects.Pipeline {
            val held = chooseAnyNumber(gather(GameObjectFilter.NonlandPermanent.youControl(), excludeSelf = true), useTargetingUI = true)
            run(Effects.ForEachInCollection(held, Effects.MoveUntilSourceLeaves(EffectTarget.IterationEntity, Zone.EXILE)))
            run(Effects.CreateToken(
                    power = 1, toughness = 1, count = held.count,
                    creatureTypes = setOf("Soldier"),
                    colors = setOf(Color.WHITE),
                imageUri = "https://cards.scryfall.io/normal/front/b/5/b5000cf8-2104-4d85-95df-29efa92256f6.jpg?1783922324"
            ))
        })
    }

    keywordAbility(KeywordAbility.chooseABackground())

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "2"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/396f9198-67b6-45d8-91b4-dc853bff9623.jpg?1783922823"
        ruling("2022-06-10", "If you exile a token nonland permanent this way, it ceases to exist. It won't be returned to the battlefield. You'll still create a Soldier creature token for it though.")
        ruling("2022-06-10", "The Soldier creature tokens stay on the battlefield even after the exiled cards return.")
        ruling("2022-06-10", "If your commander loses the choose a Background ability or stops being a Background during the game, as appropriate, it is still your commander.")
        ruling("2022-06-10", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders' combined color identities.")
        ruling("2022-06-10", "You can choose two commanders that are the same color or colors.")
        ruling("2022-06-10", "Choose a Background is a variant of the partner ability. You may have two commanders if one of them is a legendary creature with the choose a background ability and the other is a legendary Background enchantment. Backgrounds and cards with choose a Background do not interact with cards which have any other partner ability.")
        ruling("2022-06-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2022-06-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2022-06-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2022-06-10", "If you control a Background that grants an ability to commander creatures you own, and you own more than one commander creature, each of them will have that ability.")
        ruling("2022-06-10", "If Abdel Adrian leaves the battlefield before its enters-the-battlefield ability resolves, you can't exile any nonland permanents. You won't create any Soldier creature tokens in this case.")
        ruling("2022-06-10", "Cards that return to the battlefield after Abdel Adrian leaves the battlefield return under their owners' control.")
        ruling("2022-06-10", "If a card refers to a commander creature you own, a Background won't usually be counted or included for that effect. If another spell or ability causes your Background to become a creature, however, it will be included. Any effect that refers to your commander or a commander you own or control without specifying creature will apply to a Background that is your commander, as appropriate.")
        ruling("2022-06-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined (although your Background won't usually be a creature anyway).")
    }
}

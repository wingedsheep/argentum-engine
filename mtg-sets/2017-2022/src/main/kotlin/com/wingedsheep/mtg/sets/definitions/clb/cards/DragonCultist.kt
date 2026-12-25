package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DragonCultist = card("Dragon Cultist") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Enchantment — Background"
    oracleText = "Commander creatures you own have \"At the beginning of your end step, if a source you controlled " +
        "dealt 5 or more damage this turn, create a 4/4 red Dragon creature token with flying.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.you.beginningOf(Step.END),
                interveningIf = Conditions.SourcesYouControlledDealtDamageThisTurn(5),
                effect = Effects.CreateToken(
            power = 4, toughness = 4, count = 1,
            creatureTypes = setOf("Dragon"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.FLYING),
                    imageUri = "https://cards.scryfall.io/normal/front/e/3/e32b97de-9cbb-40a2-ba3b-54e861023df0.jpg?1783922319"
                )
            ),
            filter = GroupFilter(GameObjectFilter.Creature.commander().ownedByYou())
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "170"
        artist = "Cristi Balanescu"
        flavorText = "You know that mighty dracoliches will one day rule over this world. For you, that day can't come soon enough."
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e06ad968-ca7a-470b-ba3b-e0afc597b2cd.jpg?1783922743"
        ruling("2022-06-10", "You need to control the source that dealt damage only at the time that the damage was dealt. If it dies or changes control after that point, this ability will still trigger at the beginning of your end step as long as you control a commander creature with the ability.")
        ruling("2022-06-10", "Choose a Background is a variant of the partner ability. You may have two commanders if one of them is a legendary creature with the choose a background ability and the other is a legendary Background enchantment. Backgrounds and cards with choose a Background do not interact with cards which have any other partner ability.")
        ruling("2022-06-10", "The triggered ability granted by Dragon Cultist looks for the total amount of damage dealt by a single source, even if that damage wasn't dealt all at once or wasn't dealt to the same player or permanent. For example, if an attacking 3/3 creature with double strike deals 3 damage to one blocker in the first combat damage step and 3 damage to another blocker in the second combat damage step, then it has dealt a total of 6 damage and will cause this ability to trigger.")
        ruling("2022-06-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2022-06-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2022-06-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won’t have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined (although your Background won’t usually be a creature anyway).")
        ruling("2022-06-10", "If your commander loses the choose a Background ability or stops being a Background during the game, as appropriate, it is still your commander.")
        ruling("2022-06-10", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders’ combined color identities.")
        ruling("2022-06-10", "If a card refers to a commander creature you own, a Background won't usually be counted or included for that effect. If another spell or ability causes your Background to become a creature, however, it will be included. Any effect that refers to your commander or a commander you own or control without specifying creature will apply to a Background that is your commander, as appropriate.")
        ruling("2022-06-10", "If you control a Background that grants an ability to commander creatures you own, and you own more than one commander creature, each of them will have that ability.")
        ruling("2022-06-10", "You can choose two commanders that are the same color or colors.")
        ruling("2022-06-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
    }
}

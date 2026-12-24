package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val XantchaSleeperAgent = card("Xantcha, Sleeper Agent") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Phyrexian Minion"
    power = 5
    toughness = 5
    oracleText = "Xantcha enters under the control of an opponent of your choice.\n" +
        "Xantcha attacks each combat if able and can't attack its owner or planeswalkers its owner controls.\n" +
        "{3}: Xantcha's controller loses 2 life and you draw a card. Any player may activate this ability."

    replacementEffect(EntersWithChoice(ChoiceType.OPPONENT, chosenOpponentControls = true))

    staticAbility {
        ability = MustAttack(GroupFilter.source())
    }

    staticAbility {
        ability = CantAttackYou(coversPlaneswalkers = true, protectedPlayer = Player.OwnerOfSource)
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.ControllerOfSource)) then Effects.DrawCards(1)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Mark Winters"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89b03b9a-7e20-47cb-bc64-23513acea855.jpg?1783934325"
        ruling("2018-07-13", "Xantcha's controller may activate its last ability. In this case, the same player loses 2 life and draws a card.")
        ruling("2018-07-13", "Xantcha's first ability is a replacement effect that modifies how it enters the battlefield, not a triggered ability. Players can't take actions (such as activating its last ability) while Xantcha's on the battlefield before it's controlled by another player.")
        ruling("2018-07-13", "The player who draws a card when Xantcha's last ability resolves is the player who activated the ability.")
        ruling("2018-07-13", "If a player creates a token that's a copy of Xantcha, the player who creates the token is its owner, not the player under whose control it enters the battlefield. This is a change from previous rules.")
        ruling("2018-07-13", "If Xantcha can't attack for any reason (such as being tapped or having come under that player's control that turn), then it doesn't attack. If there's a cost associated with having it attack, the player isn't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2019-08-23", "In a multiplayer game, if Xantcha's owner leaves the game, Xantcha leaves the game with them. If Xantcha's controller leaves the game, Xantcha is exiled. This is a change from previous rulings due to Xantcha's updated wording.")
    }
}

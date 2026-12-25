package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val NeyaliSunsVanguard = card("Neyali, Suns' Vanguard") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Human Rebel"
    power = 3
    toughness = 3
    oracleText = "Attacking tokens you control have double strike.\n" +
        "Whenever one or more tokens you control attack a player, exile the top card of your library. " +
        "During any turn you attacked with a token, you may play that card."

    staticAbility {
        ability = GrantKeyword(Keyword.DOUBLE_STRIKE, GroupFilter(GameObjectFilter.Token.youControl().attacking()))
    }

    triggeredAbility {
        trigger = Triggers.you.attacksAPlayer(GameObjectFilter.Token.youControl())
        effect = Effects.Pipeline {
            val card = gather(CardSource.TopOfLibrary(1), lookAudience = LookAudience.None)
            exile(card)
            run(Effects.GrantMayPlayFromExile(
                from = card,
                expiry = MayPlayExpiry.Permanent,
                condition = Conditions.YouAttackedWithCreaturesThisTurn(GameObjectFilter.Token, atLeast = 1)
            ))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Bryan Sola"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b5df03d-2463-468b-b444-d946eeb1c96d.jpg?1783918164"
        ruling("2023-02-04", "The card Neyali exiles is exiled face up.")
        ruling("2023-02-04", "You can cast the exiled card if the token that attacked is still in combat, if it's left combat, if it's left the battlefield, or even if combat is over.")
        ruling("2023-02-04", "Neyali's effect doesn't change when you can cast the exiled card. For example, if you exile a sorcery card, you can cast it only during your main phase when the stack is empty.")
        ruling("2023-02-04", "Casting an exiled card causes it to leave exile. You can't cast it multiple times.")
        ruling("2023-02-04", "The second ability of Neyali, Suns' Vanguard triggers for each player you are attacking with one or more tokens. It does not trigger if you are attacking a planeswalker a player controls, but not that player.")
        ruling("2023-02-04", "The effect allowing you to cast the exiled card if you attacked with a token continues to apply even if Neyali leaves the battlefield or another player gains control of it. It also continues to apply during later turns—as long as you attacked with a token during those later turns.")
    }
}

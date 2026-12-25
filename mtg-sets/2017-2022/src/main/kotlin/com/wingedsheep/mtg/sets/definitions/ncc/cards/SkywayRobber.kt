package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient

val SkywayRobber = card("Skyway Robber") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird Rogue"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Escape—{3}{U}, Exile five other cards from your graveyard. (You may cast this card from your " +
        "graveyard for its escape cost.)\n" +
        "This creature escapes with \"Whenever this creature deals combat damage to a player, you may cast " +
        "an artifact, instant, or sorcery spell from among cards exiled with this creature without paying " +
        "its mana cost.\""

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.escape("{3}{U}", Costs.additional.ExileOtherCards(5)))

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        triggerRestriction = Conditions.Escaped
        effect = Effects.Pipeline {
            val exiled = gather(CardSource.FromLinkedExile())
            castOneForFree(exiled, filter = GameObjectFilter.Artifact or GameObjectFilter.InstantOrSorcery)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Denys Tsiperko"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7df5aaae-4fa6-4945-bdd4-577ff3235a7d.jpg?1783923367"
        ruling("2022-04-29", "If a card has multiple abilities giving you permission to cast it, such as two escape abilities or an escape ability and a flashback ability, you choose which one to apply. The others have no effect.")
        ruling("2022-04-29", "Once you begin casting a spell with escape, it immediately moves to the stack. Players can't take any other actions until you're done casting the spell.")
        ruling("2022-04-29", "The ability Skyway Robber escapes with only allows you to cast cards exiled with its escape ability the last time it escaped. If it dies and escapes again later, or if it moves to another zone and returns to the battlefield, you won't be able to cast any of the cards exiled with it before.")
        ruling("2022-04-29", "If a card with escape is put into your graveyard during your turn, you'll be able to cast it right away if it's legal to do so, before an opponent can take any actions.")
        ruling("2022-04-29", "If you cast a spell with its escape permission, you can't choose to apply any other alternative costs or to cast it without paying its mana cost. If it has any additional costs, you must pay those.")
        ruling("2022-04-29", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an escape cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was and no matter whether an alternative cost was paid.")
        ruling("2022-04-29", "After an escaped spell resolves, it returns to its owner's graveyard if it's not a permanent spell. If it is a permanent spell, it enters the battlefield and will return to its owner's graveyard if it dies later.")
        ruling("2022-04-29", "Escape's permission doesn't change when you may cast the spell from your graveyard.")
    }
}

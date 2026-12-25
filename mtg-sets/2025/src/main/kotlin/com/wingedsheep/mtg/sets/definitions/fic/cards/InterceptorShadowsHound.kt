package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val InterceptorShadowsHound = card("Interceptor, Shadow's Hound") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Dog"
    power = 4
    toughness = 3
    oracleText = "Menace\n" +
        "Assassins you control have menace.\n" +
        "Whenever you attack with one or more legendary creatures, you may pay {2}{B}. If you do, return " +
        "this card from your graveyard to the battlefield tapped and attacking."

    keywords(Keyword.MENACE)

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Assassin")))
    }

    triggeredAbility {
        trigger = Triggers.you.attacks(with = GameObjectFilter.Creature.youControl().legendary())
        triggerZone = Zone.GRAVEYARD
        effect = Effects.MayPay(ManaCost.parse("{2}{B}"), Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, ZonePlacement.TappedAndAttacking, fromZone = Zone.GRAVEYARD))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Sansyu"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30be9a07-5803-4bef-9313-391c926bfcec.jpg?1783906358"
        ruling("2025-06-06", "As Interceptor returns to the battlefield because of its triggered ability, you choose which player, planeswalker, or battle it's attacking. It doesn't have to attack the same player, planeswalker, or battle as your legendary creatures.")
        ruling("2025-06-06", "Although Interceptor's last ability causes it to enter attacking, it was never declared as an attacking creature. Abilities that trigger whenever a creature attacks won't trigger when it enters attacking.")
    }
}

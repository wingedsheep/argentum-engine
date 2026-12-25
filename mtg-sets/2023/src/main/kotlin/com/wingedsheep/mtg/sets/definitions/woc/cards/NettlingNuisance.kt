package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NettlingNuisance = card("Nettling Nuisance") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Faerie Rogue"
    power = 3
    toughness = 1
    oracleText = "Flying\n" +
        "Whenever one or more Faeries you control deal combat damage to a player, that player creates a " +
        "4/2 red Pirate creature token with \"This token can't block.\" The token is goaded for the rest of " +
        "the game. (It attacks each combat if able and attacks a player other than you if able.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.youControl().withSubtype("Faerie")).dealsCombatDamage(Recipient.AnyPlayer, batch = true)
        effect = Effects.CreateToken(
            power = 4, toughness = 2, count = 1,
            creatureTypes = setOf("Pirate"),
            colors = setOf(Color.RED),
            staticAbilities = listOf(CantBlock()),
            controller = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            imageUri = "https://cards.scryfall.io/normal/front/d/5/d5f108e7-7454-4c11-b1de-97d0bcc3c470.jpg?1783914993"
        ) then Effects.ForEachInCollection(
            CollectionSlot.CreatedTokens,
            Effects.GrantStaticAbility(
                Goaded(GroupFilter.source()), EffectTarget.IterationEntity, Duration.Permanent, gainsAbility = false
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Kevin Sidharta"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/5826d347-9160-4471-af6f-ae6712048301.jpg?1783914986"
        ruling("2023-09-01", "Normally, combat damage is dealt all at the same time. In that case, Nettling Nuisance's ability triggers once for each player that Faeries you control dealt combat damage to, regardless of how many creatures were dealing that damage. If any of those Faeries have double strike or first strike, the ability will trigger once for each player dealt damage in each combat damage step.")
        ruling("2023-09-01", "If, during a player's declare attackers step, a creature that player controls that's been goaded is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack a player, its controller isn't forced to pay that cost, so it doesn't have to attack that player.")
        ruling("2023-09-01", "If the creature doesn't meet any of the above exceptions and can attack, it must attack a player other than the controller of the spell or ability that goaded it if able. If the creature can't attack any of those players but could otherwise attack, it must attack a planeswalker an opponent controls, a battle an opponent protects, or the player that goaded it.")
        ruling("2023-09-01", "Attacking with a goaded creature doesn't cause it to stop being goaded. If there is an additional combat phase that turn, or if another player gains control of it before it stops being goaded, it must attack again if able.")
        ruling("2023-09-01", "Being goaded isn't an ability the creature has. Once it's been goaded, it must attack as detailed above even if it loses all abilities.")
    }
}

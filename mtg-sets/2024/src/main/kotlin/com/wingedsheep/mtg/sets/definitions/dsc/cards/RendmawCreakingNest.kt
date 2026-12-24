package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RendmawCreakingNest = card("Rendmaw, Creaking Nest") {
    manaCost = "{3}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Artifact Creature — Scarecrow"
    power = 5
    toughness = 5
    oracleText = "Reach, menace\n" +
        "When Rendmaw enters and whenever you play a card with two or more card types, each player creates " +
        "a tapped 2/2 black Bird creature token with flying. The tokens are goaded for the rest of the " +
        "game. (They attack each combat if able and attack a player other than you if able.)"

    keywords(Keyword.REACH, Keyword.MENACE)

    val cardTypes = listOf(
        GameObjectFilter.Artifact, GameObjectFilter.Battle, GameObjectFilter.Creature, GameObjectFilter.Enchantment, GameObjectFilter.Instant,
        GameObjectFilter.Kindred, GameObjectFilter.Land, GameObjectFilter.Planeswalker, GameObjectFilter.Sorcery
    )
    val multiType = cardTypes.flatMapIndexed { index, first ->
        cardTypes.drop(index + 1).map { second -> first and second }
    }.reduce { a, b -> a or b }

    val makeBirds = Effects.CreateToken(
        power = 2, toughness = 2,
        creatureTypes = setOf("Bird"), colors = setOf(Color.BLACK),
        keywords = setOf(Keyword.FLYING), tapped = true,
        controller = EffectTarget.PlayerRef(Player.Each),
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c94d14b1-0038-4e90-9335-54aef2890486.jpg?1783909277"
    ) then Effects.ForEachInCollection(
        CollectionSlot.CreatedTokens, Effects.Goad(EffectTarget.IterationEntity, Duration.Permanent)
    )

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.you.casts(multiType))
        effect = makeBirds
    }

    triggeredAbility {
        trigger = Triggers.you.playsLand()
        triggerRestriction = Conditions.TargetMatchesFilter(multiType, EffectTarget.TriggeringEntity)
        effect = makeBirds
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "5"
        artist = "Ryan Pancoast"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4dc2d415-fdf7-4f2d-95d0-a793ffc26491.jpg?1783909662"
        ruling("2024-09-20", "If, during a player's declare attackers step, a creature that player controls that's been goaded is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack a player, its controller isn't forced to pay that cost, so it doesn't have to attack that player.")
        ruling("2024-09-20", "If the creature doesn't meet any of the above exceptions and can attack, it must attack a player other than the controller of the spell or ability that goaded it if able. If the creature can't attack any of those players but could otherwise attack, it must attack a planeswalker an opponent controls, a battle an opponent controls, or a player who goaded it.")
        ruling("2024-09-20", "Being goaded isn't an ability the creature has. Once it's been goaded, it must attack as detailed above even if it loses all abilities.")
        ruling("2024-09-20", "The card types in Magic include artifact, battle, creature, enchantment, instant, kindred, land, planeswalker, and sorcery. Legendary, basic, and snow are supertypes, not card types; Horror and Room are subtypes, not card types.")
        ruling("2024-09-20", "Attacking with a goaded creature doesn't cause it to stop being goaded. If there is an additional combat phase that turn, or if another player gains control of it before it stops being goaded, it must attack again if able.")
        ruling("2024-09-20", "If a creature you control has been goaded by multiple opponents, it must attack one of your opponents that hasn't goaded it, as that fulfills the maximum number of goad requirements. If a creature you control has been goaded by each of your opponents, the creature must attack an opponent (rather than a planeswalker or battle), but you choose which opponent it attacks.")
    }
}

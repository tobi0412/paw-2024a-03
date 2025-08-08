/* global angular */
(function() {
  'use strict';

  angular.module('pawApp', [])
    .controller('MainCtrl', ['$http', function($http) {
      var vm = this;
      vm.loading = true;
      vm.dishes = [];

      $http.get('/api/dishes?limit=8').then(function(resp) {
        vm.dishes = resp.data || [];
      }).finally(function() {
        vm.loading = false;
      });
    }]);
})();


